
package ma.caresupply.dto;

import lombok.Getter;
import lombok.Setter;
import ma.caresupply.model.enums.Role;

@Getter
@Setter
public class UtilisateurForm {

    private String nom;
    private String email;
    private String motDePasse;
    private Role role;
    private Long etablissementId;
}
