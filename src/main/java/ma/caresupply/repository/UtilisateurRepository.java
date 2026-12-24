package ma.caresupply.repository;

import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByActif(boolean actif);
    long countByRole(Role role);
    java.util.List<Utilisateur> findTop8ByOrderByIdDesc();
}
