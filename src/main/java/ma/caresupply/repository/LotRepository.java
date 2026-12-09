package ma.caresupply.repository;

import ma.caresupply.model.produits.Lot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotRepository extends JpaRepository<Lot , Long> {
}
