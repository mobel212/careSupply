package ma.caresupply.model.approvisionnement;

import ma.caresupply.model.produits.Produit;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "lignes_commande")
public class LigneCommande {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantiteCommandee;
    private BigDecimal prixUnitaire;

    @ManyToOne
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @ManyToOne
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;


}
