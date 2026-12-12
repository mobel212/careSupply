package ma.caresupply.repository;

import ma.caresupply.model.approvisionnement.LigneReception;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneReceptionRepository extends JpaRepository<LigneReception , Long> {
}
