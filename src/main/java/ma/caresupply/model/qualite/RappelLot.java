package ma.caresupply.model.qualite;

import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.acteurs.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "rappels_lot")
public class RappelLot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateRappel;

    @Column(length = 1500)
    private String motif;

    private String statut;

    @ManyToOne
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @ManyToOne
    @JoinColumn(name = "responsable_id")
    private Utilisateur responsable;

}
