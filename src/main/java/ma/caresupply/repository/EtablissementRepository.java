
package ma.caresupply.repository;

import ma.caresupply.model.acteurs.Etablissement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtablissementRepository
        extends JpaRepository<Etablissement, Long> {
}
