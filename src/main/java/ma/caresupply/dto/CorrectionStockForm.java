package ma.caresupply.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CorrectionStockForm {
    private Long stockId;
    private Integer nouvelleQuantite;
    private String motif;
}
