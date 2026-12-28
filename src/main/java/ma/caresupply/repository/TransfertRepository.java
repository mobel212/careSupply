package ma.caresupply.repository;

import ma.caresupply.model.enums.StatutCommande;
import ma.caresupply.model.enums.StatutTransfert;
import ma.caresupply.model.transfert.Transfert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface TransfertRepository extends JpaRepository<Transfert , Long> {

    List<Transfert> findAllByOrigine_Id(Long id);

    List<Transfert> findAllByDestination_Id(Long id);

    long countByOrigine_IdAndStatut(Long id, StatutTransfert statut);
    long countByDestination_IdAndStatut(Long id, StatutTransfert statut);
    long countByDestination_Id(Long id);
    long countByDestination_IdAndStatutIn(Long id, java.util.Collection<StatutTransfert> statuts);
    List<Transfert> findTop8ByDestination_IdOrderByDateDemandeDesc(Long id);
    List<Transfert> findTop8ByOrigine_IdOrderByDateDemandeDesc(Long id);

//    @Transactional
//    @Modifying
//    @Query("update Transfert t set t.statut = ?1 where t.id = ?2")
//    int changerStatutById(StatutTransfert statutTransfert, Long id);
}
