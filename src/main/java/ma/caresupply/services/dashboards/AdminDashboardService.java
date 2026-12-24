package ma.caresupply.services.dashboards;

import ma.caresupply.dto.dashboards.AdminDashboardDTO;
import ma.caresupply.model.enums.Role;
import ma.caresupply.repository.EtablissementRepository;
import ma.caresupply.repository.FournisseurRepository;
import ma.caresupply.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AdminDashboardService {
    private final UtilisateurRepository utilisateurs;
    private final EtablissementRepository etablissements;
    private final FournisseurRepository fournisseurs;
    public AdminDashboardService(UtilisateurRepository utilisateurs, EtablissementRepository etablissements,
            FournisseurRepository fournisseurs) {
        this.utilisateurs = utilisateurs; this.etablissements = etablissements; this.fournisseurs = fournisseurs;
    }
    public AdminDashboardDTO tableauDeBord() {
        Map<String, Long> roles = new LinkedHashMap<>();
        for (Role role : Role.values()) roles.put(role.name(), utilisateurs.countByRole(role));
        return new AdminDashboardDTO(utilisateurs.count(), utilisateurs.countByActif(true),
                utilisateurs.countByActif(false), etablissements.count(), fournisseurs.count(), roles,
                utilisateurs.findTop8ByOrderByIdDesc());
    }
}
