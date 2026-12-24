package ma.caresupply.dto.dashboards;

import ma.caresupply.model.approvisionnement.Commande;
import java.util.List;

public record AcheteurDashboardDTO(long totalCommandes, long commandesEnAttenteReception,
        long commandesEnCours, long commandesLivrees, long commandesAnnulees,
        List<Commande> commandesRecentes) { }
