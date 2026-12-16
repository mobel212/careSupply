package ma.caresupply.repository;

import ma.caresupply.model.approvisionnement.Commande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface CommandeRepository extends JpaRepository<Commande , Long> {

//    Commande save(Commande commande);

    @Transactional
    @Modifying
    @Query("update Commande c set c.statut = ANNULEE where c.id = ?1")
    int annulerById(Long id);
}
