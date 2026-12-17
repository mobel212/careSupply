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

    public Commande getById(Long id){
        return commandeRepository.getById(id);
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
    }

}
