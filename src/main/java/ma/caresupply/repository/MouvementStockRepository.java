package ma.caresupply.repository;

import ma.caresupply.model.stock.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MouvementStockRepository extends JpaRepository<MouvementStock , Long> {
    java.util.List<MouvementStock> findTop8ByOrderByDateMouvementDesc();
    java.util.List<MouvementStock> findTop8ByStock_Depot_IdOrderByDateMouvementDesc(Long depotId);
}
