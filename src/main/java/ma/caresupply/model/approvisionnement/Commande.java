package ma.caresupply.model.approvisionnement;

import ma.caresupply.model.acteurs.*;
import jakarta.persistence.*;
import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.model.enums.statutCommande;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "commandes")
public class Commande {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateCommande;
    private LocalDate dateLivraisonPrevue;

    @Enumerated(EnumType.STRING)
    private statutCommande statut;

    private BigDecimal montantTotal;

    @ManyToOne
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    @ManyToOne
    @JoinColumn(name = "depot_id", nullable = false)
    private Depot depot;

    @ManyToOne
    @JoinColumn(name = "acheteur_id")
    private Utilisateur acheteur;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "commande")
    private List<Reception> receptions = new ArrayList<>();


}
