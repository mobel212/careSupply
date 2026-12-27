package ma.caresupply.repository;

import ma.caresupply.model.approvisionnement.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface LigneCommandeRepository extends JpaRepository<LigneCommande , Long> {

    LigneCommande findAllById(Long idLigneCommande);

    @Transactional
    @Modifying
    @Query("update LigneCommande lc set lc.quantiteRecue = lc.quantiteRecue + ?1 where lc.id = ?2")
    int incrementerQteRecue(int qteRecue, Long id);

}
