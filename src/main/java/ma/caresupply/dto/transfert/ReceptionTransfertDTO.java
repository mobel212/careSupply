package ma.caresupply.dto.transfert;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceptionTransfertDTO {
    private Long detailLotTransfertId;

    private int quantiteRecue;

    private String observation;
}
