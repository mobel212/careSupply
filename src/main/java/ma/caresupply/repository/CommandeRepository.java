package ma.caresupply.repository;

import ma.caresupply.model.approvisionnement.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande , Long> {
}
