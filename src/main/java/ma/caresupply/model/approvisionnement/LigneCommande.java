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
    //cet attribut va nous aider dans le service d'enregistrement dune reception
    @Column(nullable = true)
    private int quantiteRecue =0 ;

    @ManyToOne
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @ManyToOne
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;


}
