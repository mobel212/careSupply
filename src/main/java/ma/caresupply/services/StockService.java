package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.dto.CorrectionStockForm;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.enums.TypeMouvement;
import ma.caresupply.model.mongo.EvenementTracabilite;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.stock.MouvementStock;
import ma.caresupply.model.stock.Stock;
import ma.caresupply.repository.MouvementStockRepository;
import ma.caresupply.repository.StockRepository;
import ma.caresupply.services.mongo.EvenementTracabiliteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StockService {
    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final EvenementTracabiliteService evenementTracabiliteService;
    private final AlerteService alerteService;

    @Transactional(readOnly = true)
    public List<Stock> trouverTous() {
        return stockRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Stock> trouverParDepot(Long depotId) {
        return stockRepository.findByDepot_Id(depotId);
    }

    @Transactional(readOnly = true)
    public List<Stock> trouverDisponibles() {
        return stockRepository.findAvailableStocks(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Stock trouverParId(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock introuvable : " + id));
    }

    @Transactional
    public Stock corrigerStock(CorrectionStockForm form, Utilisateur utilisateur) {
        if (form.getStockId() == null) {
            throw new IllegalArgumentException("Veuillez sélectionner une ligne de stock.");
        }
        if (form.getNouvelleQuantite() == null || form.getNouvelleQuantite() < 0) {
            throw new IllegalArgumentException("La nouvelle quantité physique doit être positive ou nulle.");
        }
        if (form.getMotif() == null || form.getMotif().isBlank()) {
            throw new IllegalArgumentException("Le motif de la correction est obligatoire.");
        }

        Stock stock = trouverParId(form.getStockId());
        if (form.getNouvelleQuantite() < stock.getQuantiteReservee()) {
            throw new IllegalArgumentException(
                    "La nouvelle quantité ne peut pas être inférieure à la quantité réservée ("
                            + stock.getQuantiteReservee() + ").");
        }

        int ancienneQuantite = stock.getQuantitePhysique();
        int nouvelleQuantite = form.getNouvelleQuantite();
        int ecart = nouvelleQuantite - ancienneQuantite;

        stock.setQuantitePhysique(nouvelleQuantite);
        Stock sauvegarde = stockRepository.save(stock);

        MouvementStock mouvement = new MouvementStock();
        mouvement.setDateMouvement(LocalDateTime.now());
        mouvement.setType(TypeMouvement.CORRECTION);
        mouvement.setQuantite(ecart);
        mouvement.setMotif(form.getMotif().trim());
        mouvement.setReferenceOperation("CORR-" + sauvegarde.getId() + "-" + System.currentTimeMillis());
        mouvement.setStock(sauvegarde);
        mouvement.setUtilisateur(utilisateur);
        mouvementStockRepository.save(mouvement);

        Lot lot = sauvegarde.getLot();
        if (lot != null) {
            Map<String, Object> details = new HashMap<>();
            details.put("ancienneQuantite", ancienneQuantite);
            details.put("nouvelleQuantite", nouvelleQuantite);
            details.put("ecart", ecart);
            details.put("motif", form.getMotif().trim());

            EvenementTracabilite event = EvenementTracabilite.builder()
                    .typeEvenement("CORRECTION_STOCK")
                    .lotId(lot.getId())
                    .numeroLot(lot.getNumeroLot())
                    .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                    .quantite(ecart)
                    .sourceId(sauvegarde.getDepot() != null ? sauvegarde.getDepot().getId() : null)
                    .utilisateurId(utilisateur != null ? utilisateur.getId() : null)
                    .referenceOperation(mouvement.getReferenceOperation())
                    .details(details)
                    .build();
            evenementTracabiliteService.enregistrer(event);
        }

        alerteService.verifierEtMettreAJourAlerte(sauvegarde);
        return sauvegarde;
    }
}
