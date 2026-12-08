package ma.caresupply.model.approvisionnement;

import ma.caresupply.model.produits.Lot;
import jakarta.persistence.*;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "lignes_reception")
public class LigneReception {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantiteRecue;
    private int quantiteAcceptee;
    private int quantiteRejetee;
    private String motifEcart;

    @ManyToOne
    @JoinColumn(name = "reception_id", nullable = false)
    private Reception reception;

    @ManyToOne
    @JoinColumn(name = "ligne_commande_id")
    private LigneCommande ligneCommande;

    @ManyToOne
    @JoinColumn(name = "lot_id")
    private Lot lot;


}
