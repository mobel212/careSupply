package ma.caresupply.model.transfert;

import ma.caresupply.model.produits.Lot;
import jakarta.persistence.*;
import lombok.*;
import ma.caresupply.model.produits.Produit;

@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "lignes_transfert")
public class LigneTransfert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantiteDemandee;

    @ManyToOne
    @JoinColumn(name = "transfert_id", nullable = false)
    private Transfert transfert;

    @ManyToOne
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit ;


}
