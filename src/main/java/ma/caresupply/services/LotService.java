
package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.enums.StatutLot;
import ma.caresupply.model.mongo.EvenementTracabilite;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.produits.Produit;
import ma.caresupply.model.approvisionnement.LigneReception;
import ma.caresupply.repository.LotRepository;
import ma.caresupply.repository.ProduitRepository;
import ma.caresupply.repository.LigneReceptionRepository;
import ma.caresupply.services.mongo.EvenementTracabiliteService;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LotService {

    private final LotRepository lotRepository;
    private final ProduitRepository produitRepository;
    private final LigneReceptionRepository ligneReceptionRepository;
    private final EvenementTracabiliteService evenementTracabiliteService;

    // Afficher tous les lots
    public List<Lot> getAllLots() {
        return lotRepository.findAll();
    }

    // Rechercher un lot par son ID
    public Lot getLotById(Long id) {
        return lotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lot introuvable : " + id));
    }

    // Ajouter un lot
    public Lot saveLot(Lot lot, Long produitId, Long ligneReceptionId) {

        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit introuvable"));

        LigneReception ligneReception = ligneReceptionRepository.findById(ligneReceptionId)
                .orElseThrow(() -> new RuntimeException("Ligne de réception introuvable"));

        lot.setProduit(produit);
        lot.setLigneReception(ligneReception);

        return lotRepository.save(lot);
    }

    // Supprimer un lot
    public void deleteLot(Long id) {
        lotRepository.deleteById(id);
    }

    public Lot validerLot(Long id, Long utilisateurId) {
        Lot lot = getLotById(id);
        StatutLot ancienStatut = lot.getStatut();

        lot.setStatut(StatutLot.DISPONIBLE);
        Lot lotSauve = lotRepository.save(lot);

        enregistrerEvenementStatut(lotSauve, "LOT_VALIDE", ancienStatut, utilisateurId);
        return lotSauve;
    }

    public Lot bloquerLot(Long id, Long utilisateurId) {
        Lot lot = getLotById(id);
        StatutLot ancienStatut = lot.getStatut();

        lot.setStatut(StatutLot.BLOQUE);
        Lot lotSauve = lotRepository.save(lot);

        enregistrerEvenementStatut(lotSauve, "LOT_BLOQUE", ancienStatut, utilisateurId);
        return lotSauve;
    }

    public Lot debloquerLot(Long id, Long utilisateurId) {
        Lot lot = getLotById(id);
        StatutLot ancienStatut = lot.getStatut();

        lot.setStatut(StatutLot.DISPONIBLE);
        Lot lotSauve = lotRepository.save(lot);

        enregistrerEvenementStatut(lotSauve, "LOT_DEBLOQUE", ancienStatut, utilisateurId);
        return lotSauve;
    }

    public List<Lot> getLotsAControler() {
        return lotRepository.findAll().stream().filter(lot -> lot.getStatut() == StatutLot.EN_CONTROLE).toList();
    }



    //pour mongodb
    private void enregistrerEvenementStatut(Lot lot,
                                            String typeEvenement,
                                            StatutLot ancienStatut,
                                            Long utilisateurId) {
        Map<String, Object> details = new HashMap<>();
        details.put("ancienStatut", ancienStatut != null ? ancienStatut.name() : null);
        details.put("nouveauStatut", lot.getStatut() != null ? lot.getStatut().name() : null);
        details.put("action", typeEvenement);
        details.put("dateFabrication", lot.getDateFabrication());
        details.put("datePeremption", lot.getDatePeremption());

        Integer quantite = null;
        if (lot.getLigneReception() != null) {
            if (lot.getLigneReception().getQuantiteRecue() > 0) {
                quantite = lot.getLigneReception().getQuantiteRecue();
            } else if (lot.getLigneReception().getLigneCommande() != null) {
                quantite = lot.getLigneReception().getLigneCommande().getQuantiteCommandee();
            }
        }

        EvenementTracabilite evt = EvenementTracabilite.builder()
                .typeEvenement(typeEvenement)
                .dateEvenement(Instant.now())
                .lotId(lot.getId())
                .numeroLot(lot.getNumeroLot())
                .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                .quantite(quantite)
                .sourceId(null)
                .destinationId(null)
                .utilisateurId(utilisateurId)
                .referenceOperation("LOT-" + lot.getId())
                .details(details)
                .build();

        evenementTracabiliteService.enregistrer(evt);
    }
}
