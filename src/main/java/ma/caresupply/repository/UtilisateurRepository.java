package ma.caresupply.repository;

import ma.caresupply.model.acteurs.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur , Long> {
}
