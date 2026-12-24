package ma.caresupply.services;

import ma.caresupply.dto.CompteDTO;
import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.model.acteurs.Etablissement;
import ma.caresupply.model.acteurs.Pharmacie;
import ma.caresupply.model.acteurs.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompteService {
    private final UtilisateurService utilisateurs;

    public CompteService(UtilisateurService utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public CompteDTO compteDe(String emailAuthentifie) {
        Utilisateur utilisateur = utilisateurs.trouverParEmail(emailAuthentifie);
        Etablissement etablissement = utilisateur.getEtablissement();
        if (etablissement == null) {
            return new CompteDTO(utilisateur.getNom(), utilisateur.getEmail(), utilisateur.getRole().name(),
                    utilisateur.isActif(), false, null, null, null, null, null);
        }

        String type = etablissement instanceof Depot ? "Dépôt"
                : etablissement instanceof Pharmacie ? "Pharmacie" : etablissement.getClass().getSimpleName();
        String detailLabel = null;
        String detail = null;
        if (etablissement instanceof Depot depot && depot.getType() != null && !depot.getType().isBlank()) {
            detailLabel = "Type de dépôt";
            detail = depot.getType();
        } else if (etablissement instanceof Pharmacie pharmacie
                && pharmacie.getNumeroAutorisation() != null && !pharmacie.getNumeroAutorisation().isBlank()) {
            detailLabel = "Numéro d’autorisation";
            detail = pharmacie.getNumeroAutorisation();
        }

        return new CompteDTO(utilisateur.getNom(), utilisateur.getEmail(), utilisateur.getRole().name(),
                utilisateur.isActif(), true, etablissement.getNom(), etablissement.getAdresse(),
                type, detailLabel, detail);
    }
}
