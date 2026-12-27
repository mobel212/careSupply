package ma.caresupply.repository.mongo;

import ma.caresupply.model.mongo.EvenementTracabilite;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EvenementTracabiliteRepo extends MongoRepository<EvenementTracabilite , String> {
    List<EvenementTracabilite> findAllByOrderByDateEvenementDesc();
    List<EvenementTracabilite> findTop8ByOrderByDateEvenementDesc();
    List<EvenementTracabilite> findByLotIdOrderByDateEvenementDesc(Long lotId);

    List<EvenementTracabilite> findBySourceIdOrderByDateEvenementDesc(Long sourceId);

    List<EvenementTracabilite> findByDestinationIdOrderByDateEvenementDesc(Long destinationId);

    // Historique d'une opération (ex : transfert TRF001)
    List<EvenementTracabilite> findByReferenceOperationOrderByDateEvenementDesc(
            String referenceOperation);

    // Recherche par type d'événement
    List<EvenementTracabilite> findByTypeEvenementOrderByDateEvenementDesc(
            String typeEvenement);
}
