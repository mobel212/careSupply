package ma.caresupply.repository;

import ma.caresupply.model.produits.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    List<Produit> findAll();


    Produit findByCode(String code);

    //for bar search
    List<Produit> findByDesignationContainingIgnoreCase(String designation);

    List<Produit> findByCodeContainingIgnoreCase(String code);


}
