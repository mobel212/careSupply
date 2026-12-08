package ma.caresupply.model.stock;

import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.model.produits.Lot;
import jakarta.persistence.*;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "stocks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"depot_id", "lot_id"}))
public class Stock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantitePhysique;
    private int quantiteReservee;
    private int seuilMinimum;
    private String emplacement;

    @ManyToOne
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @ManyToOne
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

}
