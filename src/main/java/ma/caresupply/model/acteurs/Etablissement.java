package ma.caresupply.model.acteurs;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "etablissements")
@Getter @Setter @NoArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_etablissement")
public abstract class Etablissement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private String adresse;

}
