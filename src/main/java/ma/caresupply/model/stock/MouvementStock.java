package ma.caresupply.model.stock;

import ma.caresupply.model.acteurs.Utilisateur;
import jakarta.persistence.*;
import ma.caresupply.model.enums.TypeMouvement;

import java.time.LocalDateTime;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "mouvements_stock")
public class MouvementStock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateMouvement;

//    ENTREE, SORTIE, TRANSFERT, CORRECTION, PERTE
    @Enumerated(EnumType.STRING)
    private TypeMouvement type;

    private int quantite;
    private String motif;
    private String referenceOperation;

    @ManyToOne
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

}
