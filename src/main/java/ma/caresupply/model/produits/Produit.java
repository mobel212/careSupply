package ma.caresupply.model.produits;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "produits")
public class Produit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String designation;

    @Column(unique = true, nullable = false)
    private String code;

    private String categorie;
    private String conditionsConservation;
    private String contraintesDistribution;
    private boolean soumisReglesParticulieres;

    @OneToMany(mappedBy = "produit")
    private List<Lot> lots = new ArrayList<>();

}
