package ma.caresupply.model.produits;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "produits")
@org.hibernate.annotations.Check(constraints = "prix >= 0")
public class Produit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String designation;

    @Column(unique = true, nullable = false)
    private String code;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = true)
    @Digits(integer = 10, fraction = 2)
    @Column(name = "prix", nullable = false)
    private BigDecimal prix;

    private String categorie;
    private String conditionsConservation;
    private String contraintesDistribution;
    private boolean soumisReglesParticulieres;

    @OneToMany(mappedBy = "produit")
    private List<Lot> lots = new ArrayList<>();

}
