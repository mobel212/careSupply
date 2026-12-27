package ma.caresupply.services.mongo;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.mongo.EvenementTracabilite;
import ma.caresupply.repository.mongo.EvenementTracabiliteRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor

public class EvenementTracabiliteService {
    private final EvenementTracabiliteRepo repository;

    // Enregistrer un nouvel événement
    public EvenementTracabilite enregistrer(EvenementTracabilite evenement) {

        if (evenement == null) {
            throw new IllegalArgumentException(
                    "L'événement ne peut pas être null.");
        }

        if (evenement.getTypeEvenement() == null
                || evenement.getTypeEvenement().isBlank()) {
            throw new IllegalArgumentException(
                    "Le type d'événement est obligatoire.");
        }

        if (evenement.getLotId() == null) {
            throw new IllegalArgumentException(
                    "L'identifiant du lot est obligatoire.");
        }

        // Définir automatiquement la date actuelle
        if (evenement.getDateEvenement() == null) {
            evenement.setDateEvenement(Instant.now());
        }

        return repository.save(evenement);
    }

    public EvenementTracabilite enregistrerExpedition(EvenementTracabilite evenementTracabilite){
        if (evenementTracabilite == null) {
            throw new IllegalArgumentException(
                    "L'événement ne peut pas être null.");
        }
        evenementTracabilite.setTypeEvenement("TRANSFERT_EXPEDIE");
        return enregistrer(evenementTracabilite);
    }
    public EvenementTracabilite enregistrerReception(EvenementTracabilite evenementTracabilite){
        if (evenementTracabilite == null) {
            throw new IllegalArgumentException(
                    "L'événement ne peut pas être null.");
        }
        evenementTracabilite.setTypeEvenement("RECEPTIONNE");
        if (evenementTracabilite.getDateEvenement() == null) {
            evenementTracabilite.setDateEvenement(Instant.now());
        }
        return repository.save(evenementTracabilite);
    }

    // Récupérer tous les événements
    public List<EvenementTracabilite> trouverTous() {
        return repository.findAllByOrderByDateEvenementDesc();
    }
    public List<EvenementTracabilite> trouverTousPourSource(Long sourceId) {
        return repository.findBySourceIdOrderByDateEvenementDesc(sourceId);
    }
    public List<EvenementTracabilite> trouverTousPourDestination(Long destinationId) {
        return repository.findByDestinationIdOrderByDateEvenementDesc(destinationId);
    }

    // Récupérer l'historique d'un lot
    public List<EvenementTracabilite> trouverParLot(Long lotId) {
        return repository
                .findByLotIdOrderByDateEvenementDesc(lotId);
    }

    // Récupérer les événements d'une opération
    public List<EvenementTracabilite> trouverParOperation(
            String referenceOperation ) {

        return repository
                .findByReferenceOperationOrderByDateEvenementDesc(
                        referenceOperation);
    }

    // Récupérer les événements par type
    public List<EvenementTracabilite> trouverParType(
            String typeEvenement) {

        return repository
                .findByTypeEvenementOrderByDateEvenementDesc(
                        typeEvenement);
    }
}
