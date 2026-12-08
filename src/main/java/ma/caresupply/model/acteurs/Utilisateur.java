package ma.caresupply.model.acteurs;

import jakarta.persistence.*;
import ma.caresupply.model.enums.Role;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String motDePasseHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private boolean actif = true;

    @ManyToOne
    @JoinColumn(name = "etablissement_id")
    private Etablissement etablissement;

}
