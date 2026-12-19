package ma.caresupply.dto.transfert;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TransfertDTO {

    private Long depotOrigineId;

    private List<LigneTransfertDTO> lignes;
}
