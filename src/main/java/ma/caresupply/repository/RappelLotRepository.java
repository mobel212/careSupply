package ma.caresupply.repository;

import ma.caresupply.model.qualite.RappelLot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RappelLotRepository extends JpaRepository<RappelLot,Long> {
    java.util.List<RappelLot> findTop8ByOrderByDateRappelDesc();
}
