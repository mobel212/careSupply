package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.alertes.AlerteReapprovisionnement;
import ma.caresupply.model.stock.Stock;
import ma.caresupply.repository.AlerteRepository;
import ma.caresupply.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlerteService {
    public static final String STATUT_ACTIVE = "ACTIVE";
    public static final String STATUT_TRAITEE = "TRAITEE";

    private final AlerteRepository alerteRepository;
    private final StockRepository stockRepository;

    @Transactional(readOnly = true)
    public List<AlerteReapprovisionnement> trouverToutes() {
        return alerteRepository.findAllByOrderByDateCreationDesc();
    }

    @Transactional
    public int synchroniserAlertes() {
        List<Stock> tous = stockRepository.findAll();
        int creees = 0;
        for (Stock stock : tous) {
            if (verifierEtMettreAJourAlerte(stock)) {
                creees++;
            }
        }
        return creees;
    }

    @Transactional
    public boolean verifierEtMettreAJourAlerte(Stock stock) {
        if (stock == null || stock.getSeuilMinimum() <= 0) {
            return false;
        }
        int disponible = stock.getQuantitePhysique() - stock.getQuantiteReservee();
        var existante = alerteRepository.findFirstByStock_IdAndStatut(stock.getId(), STATUT_ACTIVE);

        if (disponible <= stock.getSeuilMinimum()) {
            int quantiteProposee = Math.max(stock.getSeuilMinimum() * 2 - disponible, stock.getSeuilMinimum());
            if (existante.isEmpty()) {
                AlerteReapprovisionnement alerte = new AlerteReapprovisionnement();
                alerte.setStock(stock);
                alerte.setDateCreation(LocalDateTime.now());
                alerte.setQuantiteProposee(quantiteProposee);
                alerte.setStatut(STATUT_ACTIVE);
                alerteRepository.save(alerte);
                return true;
            } else {
                AlerteReapprovisionnement alerte = existante.get();
                alerte.setQuantiteProposee(quantiteProposee);
                alerteRepository.save(alerte);
                return false;
            }
        } else if (existante.isPresent()) {
            AlerteReapprovisionnement alerte = existante.get();
            alerte.setStatut(STATUT_TRAITEE);
            alerteRepository.save(alerte);
        }
        return false;
    }

    @Transactional
    public void marquerTraitee(Long id) {
        AlerteReapprovisionnement alerte = alerteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alerte introuvable : " + id));
        alerte.setStatut(STATUT_TRAITEE);
        alerteRepository.save(alerte);
    }
}
