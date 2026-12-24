package ma.caresupply.model.mongo;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "rapports_qualite")
public class RapportQualite {

    @Id
    private String id;

    private Long controleId;

    private Long lotId;
    private String numeroLot;

    private Long produitId;
    private String codeProduit;
    private String designationProduit;

    private Long utilisateurId;
    private String nomUtilisateur;

    private Instant dateControle;

    private String typeControle;
    private String resultat;
    private String observations;

    private List<Map<String, Object>> criteresControle;

    private String referenceOperation;
}
