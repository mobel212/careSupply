package ma.caresupply.model.audit;

import ma.caresupply.model.acteurs.Utilisateur;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "audit_operations")
public class AuditOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateOperation;
    private String action;

    @Column(length = 2000)
    private String justification;

    private String referenceObjet;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
}

