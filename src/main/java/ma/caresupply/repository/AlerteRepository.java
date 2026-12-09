package ma.caresupply.repository;

import ma.caresupply.model.alertes.AlerteReapprovisionnement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlerteRepository extends JpaRepository<AlerteReapprovisionnement,Long> {
}
