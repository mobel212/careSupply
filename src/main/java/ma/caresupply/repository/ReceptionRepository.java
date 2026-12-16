package ma.caresupply.repository;


import ma.caresupply.model.approvisionnement.Reception;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReceptionRepository extends JpaRepository<Reception , Long> {

    List<Reception> findAllByCommande_id(Long commande_id);
    List<Reception> findAllByStatut(String statut);
}
