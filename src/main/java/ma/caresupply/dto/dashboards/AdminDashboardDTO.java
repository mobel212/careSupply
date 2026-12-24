package ma.caresupply.dto.dashboards;

import ma.caresupply.model.acteurs.Utilisateur;
import java.util.List;
import java.util.Map;

public record AdminDashboardDTO(long totalUtilisateurs, long utilisateursActifs,
        long utilisateursInactifs, long totalEtablissements, long totalFournisseurs,
        Map<String, Long> repartitionRoles, List<Utilisateur> utilisateursRecents) { }
