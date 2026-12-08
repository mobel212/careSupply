package ma.caresupply.model.acteurs;

import jakarta.persistence.*;
import lombok.*;
@Getter @Setter @NoArgsConstructor
@Entity
@DiscriminatorValue("DEPOT")
public class Depot extends Etablissement {
    private String type;
    private boolean actif = true;

}
