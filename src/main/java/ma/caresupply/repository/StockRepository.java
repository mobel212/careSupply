package ma.caresupply.repository;

import ma.caresupply.model.enums.StatutLot;
import ma.caresupply.model.stock.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    long countByDepot_Id(Long depotId);
    List<Stock> findByDepot_Id(Long depotId);
    Optional<Stock> findByDepot_IdAndLot_Id(Long depotId, Long lotId);
    long countByDepot_IdAndLot_Statut(Long depotId, StatutLot statut);

    @Query("select s from Stock s where s.lot.statut = ma.caresupply.model.enums.StatutLot.DISPONIBLE and s.quantitePhysique > s.quantiteReservee and (s.lot.datePeremption is null or s.lot.datePeremption >= :today) order by s.lot.produit.designation asc, s.lot.datePeremption asc")
    List<Stock> findAvailableStocks(LocalDate today);

    @Query("select s from Stock s where s.quantitePhysique - s.quantiteReservee <= s.seuilMinimum and s.seuilMinimum > 0")
    List<Stock> findLowStocks();

    @Query("select coalesce(sum(s.quantitePhysique - s.quantiteReservee), 0) from Stock s where s.depot.id = :depotId and s.lot.statut = ma.caresupply.model.enums.StatutLot.DISPONIBLE and s.quantitePhysique > s.quantiteReservee")
    long sumDisponibleByDepotId(Long depotId);

    @Query("select count(distinct s.lot.id) from Stock s where s.depot.id = :depotId and s.lot.statut = ma.caresupply.model.enums.StatutLot.DISPONIBLE and s.quantitePhysique > s.quantiteReservee")
    long countLotsDisponiblesByDepotId(Long depotId);

    @Query("select count(distinct s.lot.id) from Stock s where s.depot.id = :depotId and s.lot.statut = ma.caresupply.model.enums.StatutLot.DISPONIBLE and s.quantitePhysique > s.quantiteReservee and s.lot.datePeremption between :today and :limitDate")
    long countExpiringLots(Long depotId, LocalDate today, LocalDate limitDate);
}
