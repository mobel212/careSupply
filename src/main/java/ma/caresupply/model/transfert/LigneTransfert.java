package ma.caresupply.model.transfert;

import ma.caresupply.model.produits.Lot;
import jakarta.persistence.*;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "lignes_transfert")
public class LigneTransfert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantiteDemandee;
    private int quantiteExpediee;
    private int quantiteRecue;
    private int quantiteEcart;

    @ManyToOne
    @JoinColumn(name = "transfert_id", nullable = false)
    private Transfert transfert;

    @ManyToOne
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;


}
