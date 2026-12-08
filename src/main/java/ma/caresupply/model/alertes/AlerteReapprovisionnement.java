package ma.caresupply.model.alertes;

import ma.caresupply.model.stock.Stock;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "alertes_reapprovisionnement")
public class AlerteReapprovisionnement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateCreation;
    private int quantiteProposee;
    private String statut;

    @ManyToOne
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;


}
