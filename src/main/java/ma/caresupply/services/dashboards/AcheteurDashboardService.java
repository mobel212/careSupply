package ma.caresupply.services.dashboards;

import ma.caresupply.dto.dashboards.AcheteurDashboardDTO;
import ma.caresupply.model.enums.StatutCommande;
import ma.caresupply.repository.CommandeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AcheteurDashboardService {
    private final CommandeRepository commandes;
    public AcheteurDashboardService(CommandeRepository commandes) { this.commandes = commandes; }
    public AcheteurDashboardDTO tableauDeBord() {
        return new AcheteurDashboardDTO(commandes.count(),
                commandes.countByStatutIn(List.of(StatutCommande.VALIDEE, StatutCommande.EN_COURS,
                        StatutCommande.PARTIELLEMENT_LIVREE)),
                commandes.countByStatutIn(List.of(StatutCommande.VALIDEE, StatutCommande.EN_COURS)),
                commandes.countByStatut(StatutCommande.LIVREE), commandes.countByStatut(StatutCommande.ANNULEE),
                commandes.findTop8ByOrderByDateCommandeDesc());
    }
}
