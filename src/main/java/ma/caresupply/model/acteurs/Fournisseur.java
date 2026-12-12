package ma.caresupply.model.acteurs;

import jakarta.persistence.*;
import lombok.*;
import ma.caresupply.model.approvisionnement.Commande;

import java.util.List;

@Entity
@Table(name = "fournisseurs")
@Getter @Setter
@NoArgsConstructor
public class Fournisseur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private String adresse;
    private String telephone;
    private String email;

    @OneToMany(mappedBy = "fournisseur")
    private List<Commande> commandes;


}
