package ma.caresupply.repository;

import ma.caresupply.model.stock.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock , Long> {
    List<Stock> findByDepot_Id(Long depotId);

    Optional<Stock> findByDepot_IdAndLot_Id(Long depotId, Long lotId);
}
