package ma.caresupply.repository;

import ma.caresupply.model.qualite.ControleQualite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ControleQualiteRepository  extends JpaRepository<ControleQualite , Long> {
    java.util.List<ControleQualite> findTop8ByOrderByDateControleDesc();
}
