package ma.caresupply.model.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "evenements_tracabilite")
public class EvenementTracabilite {

    @Id
    private String id;

    private String typeEvenement;

    private Instant dateEvenement;

    private Long lotId;

    private String numeroLot;

    private Long produitId;

    private Integer quantite;

    private Long sourceId;

    private Long destinationId;

    private Long utilisateurId;

    private String referenceOperation;

    private Map<String, Object> details;
}

