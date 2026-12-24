package ma.caresupply.repository;

import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.enums.StatutLot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotRepository extends JpaRepository<Lot , Long> {
    long countByStatut(StatutLot statut);
}
