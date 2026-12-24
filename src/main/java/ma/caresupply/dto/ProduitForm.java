package ma.caresupply.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class ProduitForm {
    @NotBlank
    private String designation;
    @NotBlank
    private String code;
    private String categorie;
    private String conditionsConservation;
    private String contraintesDistribution;
    private boolean soumisReglesParticulieres;
    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal prix;
}
