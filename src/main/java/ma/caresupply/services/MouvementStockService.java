package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.stock.MouvementStock;
import ma.caresupply.repository.MouvementStockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MouvementStockService {
    private final MouvementStockRepository mouvementStockRepository;

    @Transactional(readOnly = true)
    public List<MouvementStock> trouverTous() {
        return mouvementStockRepository.findAllByOrderByDateMouvementDesc();
    }

    @Transactional(readOnly = true)
    public List<MouvementStock> trouverParDepot(Long depotId) {
        return mouvementStockRepository.findByStock_Depot_IdOrderByDateMouvementDesc(depotId);
    }
}
