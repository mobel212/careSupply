package ma.caresupply.repository;

import ma.caresupply.model.stock.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {
    List<MouvementStock> findTop8ByOrderByDateMouvementDesc();
    List<MouvementStock> findTop8ByStock_Depot_IdOrderByDateMouvementDesc(Long depotId);
    List<MouvementStock> findAllByOrderByDateMouvementDesc();
    List<MouvementStock> findByStock_Depot_IdOrderByDateMouvementDesc(Long depotId);
}
