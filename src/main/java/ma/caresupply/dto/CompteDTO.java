package ma.caresupply.dto;

public record CompteDTO(
        String nom,
        String email,
        String role,
        boolean actif,
        boolean avecEtablissement,
        String nomEtablissement,
        String adresseEtablissement,
        String typeEtablissement,
        String libelleInformationComplementaire,
        String informationComplementaire) {
}
