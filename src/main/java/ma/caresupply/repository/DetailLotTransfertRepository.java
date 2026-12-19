package ma.caresupply.repository;

import ma.caresupply.model.transfert.DetailLotTransfert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetailLotTransfertRepository extends JpaRepository<DetailLotTransfert , Long> {
    List<DetailLotTransfert>
    findByLigneTransfert_Transfert_Id(Long transfertId);

    void deleteByLigneTransfert_Transfert_Id(Long transfertId);
}
