
package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.enums.StatutLot;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.produits.Produit;
import ma.caresupply.model.approvisionnement.LigneReception;
import ma.caresupply.repository.LotRepository;
import ma.caresupply.repository.ProduitRepository;
import ma.caresupply.repository.LigneReceptionRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LotService {

    private final LotRepository lotRepository;
    private final ProduitRepository produitRepository;
    private final LigneReceptionRepository ligneReceptionRepository;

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

    public Lot validerLot(Long id) {
        Lot lot = getLotById(id);
        lot.setStatut(StatutLot.DISPONIBLE);
        return lotRepository.save(lot);
    }

    public Lot bloquerLot(Long id) {
        Lot lot = getLotById(id);
        lot.setStatut(StatutLot.BLOQUE);
        return lotRepository.save(lot);
    }

    // 6. Débloquer un lot
    public Lot debloquerLot(Long id) {
        Lot lot = getLotById(id);

        lot.setStatut(StatutLot.DISPONIBLE);

        return lotRepository.save(lot);
    }

    public List<Lot> getLotsAControler() {
        return lotRepository.findAll().stream().filter(lot -> lot.getStatut() == StatutLot.EN_CONTROLE).toList();
    }
}
