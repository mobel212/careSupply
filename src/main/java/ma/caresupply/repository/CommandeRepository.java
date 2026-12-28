package ma.caresupply.repository;

import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.enums.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
//import java.util.Collection;


@Repository
public interface CommandeRepository extends JpaRepository<Commande , Long> {

    long countByStatut(StatutCommande statut);
    long countByStatutIn(java.util.Collection<StatutCommande> statuts);
    List<Commande> findTop8ByOrderByDateCommandeDesc();

//    Commande save(Commande commande);


    @Transactional
    @Modifying
    @Query("update Commande c set c.statut = ?1 where c.id = ?2")
    int changerStatutById(StatutCommande statut , Long id);
}
