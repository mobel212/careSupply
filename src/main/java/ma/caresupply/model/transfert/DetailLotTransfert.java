package ma.caresupply.model.transfert;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import ma.caresupply.model.produits.Lot;

@Getter
@Setter
@ToString
@Entity
@Table(name = "detail_lot_transfert")
public class DetailLotTransfert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private LigneTransfert ligneTransfert;

    @ManyToOne
    private Lot lot;

    private int quantiteExpediee;

    private int quantiteRecue;
    private String observation;

}