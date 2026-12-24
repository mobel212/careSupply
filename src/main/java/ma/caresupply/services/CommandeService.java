package ma.caresupply.services;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.approvisionnement.LigneCommande;
import ma.caresupply.model.enums.StatutCommande;
import ma.caresupply.repository.CommandeRepository;
import ma.caresupply.repository.DepotRepository;
import ma.caresupply.repository.FournisseurRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommandeService {
    private final CommandeRepository commandeRepository ;
    private final FournisseurRepository fournisseurRepository ;
    private final DepotRepository depotRepository ;
    private final ma.caresupply.repository.ProduitRepository produitRepository;
    public List<Commande> getListeCommandes(){
        return commandeRepository.findAll() ;
    }

    public List<Fournisseur> getListeFournisseurs(){
        return fournisseurRepository.findAll();
    }
    public List<Depot> getListeDepots(){
        return depotRepository.findAll();
    }

    public Commande save(Commande commande){
        return commandeRepository.save(commande);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Commande getById(Long id){
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Commande introuvable"));
        commande.getLignes().size();
        return commande;
    }


    public boolean annulerById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Commande introuvable"));

        if (commande.getStatut() == StatutCommande.EN_ATTENTE || commande.getStatut() == StatutCommande.EN_COURS) {
            commandeRepository.changerStatutById(StatutCommande.ANNULEE,id);
            return true; // Cancellation succeeded
        }

        return false;

    }


    public void changerStatutCommande(Long id , StatutCommande statutCommande){
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Commande introuvable"));

        commandeRepository.changerStatutById(statutCommande, id);
    }


    public void enregistrerLignesCommandes(Commande commande , BindingResult result){

        // 1. Remplir le lien bidirectionnel avant la validation métier
        if (commande.getLignes() != null) {
            commande.getLignes().forEach(l -> l.setCommande(commande));
        }

        // 2. Validation complémentaire : au moins une ligne valide
        if (commande.getLignes() == null || commande.getLignes().isEmpty()) {
            result.reject("commande.lignes.vide",
                    "La commande doit contenir au moins une ligne.");
        } else {
            for (int i = 0; i < commande.getLignes().size(); i++) {
                LigneCommande ligne = commande.getLignes().get(i);
                if (ligne.getProduit() == null || ligne.getProduit().getId() == null) {
                    result.rejectValue("lignes[" + i + "].produit",
                            "commande.ligne.produit.requis",
                            "Le produit est obligatoire.");
                    ligne.setPrixUnitaire(null);
                } else {
                    ma.caresupply.model.produits.Produit produit = produitRepository.findById(ligne.getProduit().getId()).orElse(null);
                    if (produit == null || produit.getPrix() == null) {
                        result.rejectValue("lignes[" + i + "].produit", "produit.invalide", "Produit introuvable.");
                        ligne.setPrixUnitaire(null);
                    } else {
                        ligne.setProduit(produit);
                        ligne.setPrixUnitaire(produit.getPrix().setScale(2, java.math.RoundingMode.HALF_UP));
                    }
                }
                if (ligne.getQuantiteCommandee() <= 0) {
                    result.rejectValue("lignes[" + i + "].quantiteCommandee",
                            "commande.ligne.quantite.invalide",
                            "La quantité doit être supérieure à zéro.");
                }
                if (ligne.getPrixUnitaire() == null
                        || ligne.getPrixUnitaire().signum() < 0) {
                    result.rejectValue("lignes[" + i + "].prixUnitaire",
                            "commande.ligne.prix.invalide",
                            "Le prix unitaire doit être positif ou nul.");
                }
            }
        }
        if (!result.hasErrors()) {
            java.math.BigDecimal total = commande.getLignes().stream()
                    .map(l -> l.getPrixUnitaire().multiply(java.math.BigDecimal.valueOf(l.getQuantiteCommandee())))
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            commande.setMontantTotal(total.setScale(2, java.math.RoundingMode.HALF_UP));
        }
    }

    @org.springframework.transaction.annotation.Transactional
    public Commande preparerCommande(Commande soumise, Commande existante, BindingResult result) {
        List<LigneCommande> lignes = soumise.getLignes();
        if (lignes == null || lignes.isEmpty()) {
            result.reject("commande.lignes.vide", "La commande doit contenir au moins une ligne.");
            return null;
        }
        if (soumise.getFournisseur() == null || soumise.getFournisseur().getId() == null)
            result.rejectValue("fournisseur", "fournisseur.requis", "Le fournisseur est obligatoire.");
        if (soumise.getDepot() == null || soumise.getDepot().getId() == null)
            result.rejectValue("depot", "depot.requis", "Le dépôt est obligatoire.");
        java.util.Map<Long, LigneCommande> anciennes = new java.util.HashMap<>();
        if (existante != null) for (LigneCommande l : existante.getLignes()) anciennes.put(l.getId(), l);
        java.util.Set<Long> gardees = new java.util.HashSet<>();
        List<LigneCommande> resolues = new java.util.ArrayList<>();
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;

        for (int i = 0; i < lignes.size(); i++) {
            LigneCommande entree = lignes.get(i);
            if (entree.getProduit() == null || entree.getProduit().getId() == null) {
                result.rejectValue("lignes[" + i + "].produit", "produit.requis", "Le produit est obligatoire.");
                continue;
            }
            if (entree.getQuantiteCommandee() <= 0) {
                result.rejectValue("lignes[" + i + "].quantiteCommandee", "quantite.invalide", "La quantité doit être supérieure à zéro.");
                continue;
            }
            if (entree.getId() != null && (existante == null || !anciennes.containsKey(entree.getId()) || gardees.contains(entree.getId()))) {
                result.rejectValue("lignes[" + i + "].id", "ligne.invalide", "Cette ligne de commande est invalide.");
                continue;
            }
            ma.caresupply.model.produits.Produit produit = produitRepository.findById(entree.getProduit().getId()).orElse(null);
            if (produit == null || produit.getPrix() == null || produit.getPrix().signum() < 0) {
                result.rejectValue("lignes[" + i + "].produit", "produit.invalide", "Le produit ou son prix est invalide.");
                continue;
            }
            LigneCommande ancienne = existante == null ? null : anciennes.get(entree.getId());
            boolean produitInchange = ancienne != null && ancienne.getProduit().getId().equals(produit.getId());
            if (ancienne != null && ancienne.getQuantiteRecue() > 0 && !produitInchange) {
                result.rejectValue("lignes[" + i + "].produit", "produit.deja.recu", "Un produit déjà reçu ne peut pas être remplacé.");
                continue;
            }
            if (ancienne != null && entree.getQuantiteCommandee() < ancienne.getQuantiteRecue()) {
                result.rejectValue("lignes[" + i + "].quantiteCommandee", "quantite.deja.recue", "La quantité ne peut pas être inférieure à la quantité déjà reçue.");
                continue;
            }
            LigneCommande resolue = new LigneCommande();
            if (ancienne != null) {
                resolue.setId(ancienne.getId());
                resolue.setQuantiteRecue(ancienne.getQuantiteRecue());
            }
            resolue.setProduit(produit);
            resolue.setQuantiteCommandee(entree.getQuantiteCommandee());
            resolue.setPrixUnitaire(produitInchange && ancienne.getPrixUnitaire() != null
                    ? ancienne.getPrixUnitaire().setScale(2, java.math.RoundingMode.HALF_UP)
                    : produit.getPrix().setScale(2, java.math.RoundingMode.HALF_UP));
            resolue.setCommande(existante == null ? soumise : existante);
            resolues.add(resolue);
            if (ancienne != null) gardees.add(ancienne.getId());
            total = total.add(resolue.getPrixUnitaire().multiply(java.math.BigDecimal.valueOf(resolue.getQuantiteCommandee())));
        }
        if (existante != null) for (LigneCommande old : existante.getLignes()) {
            if (!gardees.contains(old.getId()) && old.getQuantiteRecue() > 0)
                result.reject("ligne.recue.supprimee", "Une ligne déjà reçue ne peut pas être supprimée.");
        }
        if (result.hasErrors()) return null;

        Commande cible = existante == null ? soumise : existante;
        if (existante == null) {
            // Replace submitted lines with canonical lines resolved from the database.
            cible.getLignes().clear();
        } else {
            cible.setFournisseur(soumise.getFournisseur());
            cible.setDepot(soumise.getDepot());
            cible.setDateLivraisonPrevue(soumise.getDateLivraisonPrevue());
            cible.getLignes().removeIf(l -> !gardees.contains(l.getId()) && l.getQuantiteRecue() == 0);
        }
        for (LigneCommande l : resolues) {
            if (l.getId() != null) {
                LigneCommande managed = anciennes.get(l.getId());
                managed.setProduit(l.getProduit());
                managed.setQuantiteCommandee(l.getQuantiteCommandee());
                managed.setPrixUnitaire(l.getPrixUnitaire());
            } else {
                l.setCommande(cible);
                cible.getLignes().add(l);
            }
        }
        cible.setMontantTotal(total.setScale(2, java.math.RoundingMode.HALF_UP));
        return cible;
    }

}
