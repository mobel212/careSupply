package ma.caresupply.model.acteurs;

import jakarta.persistence.*;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@DiscriminatorValue("PHARMACIE")
public class Pharmacie extends Etablissement {
    private String numeroAutorisation;
    private boolean active = true;

}
