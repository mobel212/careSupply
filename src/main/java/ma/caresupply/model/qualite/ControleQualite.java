package ma.caresupply.model.qualite;

import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.acteurs.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "controles_qualite")
public class ControleQualite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateControle;
    // conforme , non conforme , reserve
    private String resultat;

    @Column(length = 2000)
    private String observations;

    private boolean valide;

    @ManyToOne
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @ManyToOne
    @JoinColumn(name = "controleur_id")
    private Utilisateur controleur;


}
