package ma.caresupply.repository;


import ma.caresupply.model.approvisionnement.Reception;
import ma.caresupply.model.enums.StatutReception;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReceptionRepository extends JpaRepository<Reception , Long> {

    List<Reception> findAllByCommande_id(Long commande_id);
    List<Reception> findAllByStatut(StatutReception statut);
    long countByStatut(StatutReception statut);
    long countByCommande_Depot_Id(Long depotId);
    long countByCommande_Depot_IdAndStatut(Long depotId, StatutReception statut);
    List<Reception> findTop8ByOrderByDateReceptionDesc();
    List<Reception> findTop8ByCommande_Depot_IdOrderByDateReceptionDesc(Long depotId);
}
