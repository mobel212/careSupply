package ma.caresupply.repository;

import ma.caresupply.model.alertes.AlerteReapprovisionnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlerteRepository extends JpaRepository<AlerteReapprovisionnement, Long> {
    List<AlerteReapprovisionnement> findAllByOrderByDateCreationDesc();
    List<AlerteReapprovisionnement> findByStatutOrderByDateCreationDesc(String statut);
    Optional<AlerteReapprovisionnement> findFirstByStock_IdAndStatut(Long stockId, String statut);
}
