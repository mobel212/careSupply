
package ma.caresupply.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
// Comme Etablissement est une classe abstraite, nous avons utiliser un formulaire DTO pour gérer les deux types : Depot et Pharmacie.
public class EtablissementForm {

    private String type;
    private String nom;
    private String adresse;

    // Informations spécifiques au dépôt
    private String typeDepot;

    // Informations spécifiques à la pharmacie
    private String numeroAutorisation;
}
