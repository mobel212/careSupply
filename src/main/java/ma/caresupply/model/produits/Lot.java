package ma.caresupply.model.produits;

import ma.caresupply.model.approvisionnement.LigneReception;
import ma.caresupply.model.enums.StatutLot;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "lots")
public class Lot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String numeroLot;

    private LocalDate dateFabrication;
    private LocalDate datePeremption;

//    EN_CONTROLE, DISPONIBLE, BLOQUE, RAPPELE, PERIME

    @Enumerated(EnumType.STRING)
    private StatutLot statut;

    @ManyToOne
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @ManyToOne
    @JoinColumn(name = "ligne_reception_id")
    private LigneReception ligneReception;

}