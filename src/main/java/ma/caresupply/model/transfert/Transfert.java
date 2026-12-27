package ma.caresupply.model.transfert;

import ma.caresupply.model.acteurs.*;
import jakarta.persistence.*;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.enums.StatutTransfert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
@Getter @Setter @NoArgsConstructor @ToString(exclude = "lignes")
@Entity
@Table(name = "transferts")
public class Transfert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateDemande;
    private LocalDateTime dateExpedition;
    private LocalDateTime dateReception;

//    DEMANDE, APPROUVE, EN_PREPARATION, EXPEDIE, RECU_PARTIELLEMENT, RECU,  ANNULE
    @Enumerated(EnumType.STRING)
    private StatutTransfert statut;

    @ManyToOne
    @JoinColumn(name = "etablissement_origine_id", nullable = false)
    private Etablissement origine;

    @ManyToOne
    @JoinColumn(name = "etablissement_destination_id", nullable = false)
    private Etablissement destination;

    @ManyToOne
    @JoinColumn(name = "demandeur_id")
    private Utilisateur demandeur;

    @OneToMany(mappedBy = "transfert", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneTransfert> lignes = new ArrayList<>();


}
