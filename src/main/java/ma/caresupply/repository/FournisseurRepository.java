package ma.caresupply.repository;

import ma.caresupply.model.acteurs.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FournisseurRepository extends JpaRepository<Fournisseur , Long> {

    List<Fournisseur> findAll() ;

}
