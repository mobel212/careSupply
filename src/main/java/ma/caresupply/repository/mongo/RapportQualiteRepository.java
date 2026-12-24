package ma.caresupply.repository.mongo;

import ma.caresupply.model.mongo.RapportQualite;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface RapportQualiteRepository
        extends MongoRepository<RapportQualite, String> {

    List<RapportQualite> findByLotIdOrderByDateControleDesc(Long lotId);

    List<RapportQualite> findByUtilisateurIdOrderByDateControleDesc(Long utilisateurId);

    List<RapportQualite> findByReferenceOperation(String referenceOperation);

}
