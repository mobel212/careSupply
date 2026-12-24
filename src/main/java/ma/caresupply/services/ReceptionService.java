package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.approvisionnement.LigneCommande;
import ma.caresupply.model.approvisionnement.LigneReception;
import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.approvisionnement.Reception;
import ma.caresupply.model.enums.StatutReception;
import ma.caresupply.model.mongo.EvenementTracabilite;
import ma.caresupply.repository.ReceptionRepository;
import ma.caresupply.services.mongo.EvenementTracabiliteService;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReceptionService {
    private final ReceptionRepository receptionRepository ;
    private final LigneCommandeService ligneCommandeService ;
    private final EvenementTracabiliteService evenementTracabiliteService;
    private final CommandeService commandeService;
    public List<Reception> afficherReceptionsParCommande(Long idCommande){
        return receptionRepository.findAllByCommande_id(idCommande);
    }

    public List<Reception> afficherAllReceptions(){
        return receptionRepository.findAll();
    }
    @Transactional
    public Reception ajouterReception(Reception reception){
        if (reception.getCommande() == null || reception.getCommande().getId() == null) {
            throw new IllegalArgumentException("La commande est obligatoire pour enregistrer une réception.");
        }
        Commande commande = commandeService.getById(reception.getCommande().getId());
        reception.setCommande(commande);
        for (int i=0 ; i< reception.getLignes().size() ; i++){
            LigneReception ligneReception = reception.getLignes().get(i);
            if (ligneReception.getLigneCommande() == null || ligneReception.getLigneCommande().getId() == null) {
                throw new IllegalArgumentException("Une ligne de commande est obligatoire pour chaque ligne reçue.");
            }
            LigneCommande lc = ligneCommandeService.getById(ligneReception.getLigneCommande().getId());
            if (lc.getCommande() == null || !commande.getId().equals(lc.getCommande().getId())) {
                throw new IllegalArgumentException("La ligne de commande ne correspond pas à la commande sélectionnée.");
            }
            ligneReception.setLigneCommande(lc);
            int qteRecue = reception.getLignes().get(i).getQuantiteAcceptee();
            ligneCommandeService.incrementerQteRecueLigneCommande(qteRecue , lc.getId());

            //traitement pour partie nosql
            EvenementTracabilite event = new EvenementTracabilite();
            event.setSourceId(commande.getFournisseur() != null ? commande.getFournisseur().getId() : null);
            event.setDestinationId(commande.getDepot() != null ? commande.getDepot().getId() : null);
            event.setUtilisateurId(commande.getAcheteur() != null ? commande.getAcheteur().getId() : null);
            event.setProduitId(lc.getProduit() != null ? lc.getProduit().getId() : null);
            event.setQuantite(qteRecue);
            event.setReferenceOperation(reception.getNumeroBonReception());
            Map<String, Object> details = new HashMap<>();
            details.put("commandeId", lc.getCommande().getId());
            if (event.getSourceId() != null) {
                details.put("fournisseurId", event.getSourceId());
                details.put("fournisseurNom", commande.getFournisseur().getNom());
            }
            details.put("quantiteRecue", lc.getQuantiteRecue());
            details.put("quantiteCommandee", lc.getQuantiteCommandee());
            details.put("statutReception", reception.getStatut() != null ? reception.getStatut().name() : null);
            evenementTracabiliteService.enregistrerReception(event);

        }
        return receptionRepository.save(reception);
    }

    public List<Reception> afficherReceptionsParStatut(StatutReception statutReception){
        return receptionRepository.findAllByStatut(String.valueOf(statutReception));
    }


    public Reception afficherReception(Long receptionId) {
        return receptionRepository.findById(receptionId).
                orElseThrow(() -> new RuntimeException("Reception introuvable : " + receptionId));
    }

    @Transactional
    public void enregistreLignesReception(Reception reception , BindingResult result){
        //assurer que chaque ligne de reception est bien associee a une reception
        if (reception.getLignes() != null){
            reception.getLignes().forEach(l->l.setReception(reception));
        }

        if (reception.getLignes() == null || reception.getLignes().isEmpty()){
            result.reject("reception.lignes.vide",
                    "La reception doit contenir au moins une ligne pour qu'il soit enregistrer.");
        }else {
            for (int i = 0 ; i<reception.getLignes().size() ; i++){
                LigneReception ligneReception = reception.getLignes().get(i);
                if (ligneReception.getLigneCommande() == null || ligneReception.getLigneCommande().getId() == null) {
                    result.rejectValue("lignes[" + i + "].ligneReception",
                            "reception.ligneCommande.requis",
                            "La ligne de reception est obligatoire.");
                }
                else {
                    int qteRecue = ligneReception.getQuantiteRecue();
                    int qteAcceptee = ligneReception.getQuantiteAcceptee();
                    int qteRejetee = ligneReception.getQuantiteRejetee();

                    if (qteRecue < 0 || qteAcceptee < 0 || qteRejetee < 0) {
                        result.rejectValue(
                                "lignes[" + i + "].quantiteRecue",
                                "reception.quantite.negative",
                                "Les quantités ne peuvent pas être négatives."
                        );
                    }

                    int qteRestante = ligneCommandeService.getQuantiteRestante(ligneReception.getLigneCommande().getId());
                    if (qteRecue > qteRestante) {
                        result.rejectValue(
                                "lignes[" + i + "].quantiteRecue",
                                "reception.ligneCommande.quantiteRecue",
                                "La quantité reçue (" + qteRecue + ") dépasse la quantité restante (" + qteRestante + ")."
                        );
                    }

                    if ((qteAcceptee + qteRejetee) > qteRecue) {
                        result.rejectValue(
                                "lignes[" + i + "].quantiteAcceptee",
                                "reception.ligneCommande.quantiteAccepteeEtRejetee",
                                "La somme des quantités acceptée et rejetée ne peut pas dépasser la quantité reçue."
                        );
                    }
                }
            }
        }

    }

}
