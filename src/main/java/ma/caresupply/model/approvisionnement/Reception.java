package ma.caresupply.model.approvisionnement;

import jakarta.persistence.*;
import ma.caresupply.model.enums.StatutReception;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "receptions")
public class Reception {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateReception;
    private String numeroBonReception;

//    EN_ATTENTE,PARTIELLE,COMPLETE,REFUSEE
    @Enumerated(EnumType.STRING)
    private StatutReception statut;

    @ManyToOne
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @OneToMany(mappedBy = "reception", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneReception> lignes = new ArrayList<>();

}
