package ma.caresupply.repository;

import ma.caresupply.model.acteurs.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur , Long> {
}
