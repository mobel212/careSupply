package ma.caresupply.controller.dashboards;

import ma.caresupply.services.StockService;
import ma.caresupply.services.TransfertService;
import ma.caresupply.services.UtilisateurService;
import ma.caresupply.services.dashboards.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PharmacieDisponibiliteController {
    private final DashboardService dashboards;
    private final UtilisateurService utilisateurs;
    private final StockService stockService;
    private final TransfertService transfertService;

    public PharmacieDisponibiliteController(DashboardService dashboards,
                                            UtilisateurService utilisateurs,
                                            StockService stockService,
                                            TransfertService transfertService) {
        this.dashboards = dashboards;
        this.utilisateurs = utilisateurs;
        this.stockService = stockService;
        this.transfertService = transfertService;
    }

    @GetMapping("/pharmacie/tableau-de-bord")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String tableauDeBord(Authentication authentication, Model model) {
        var user = utilisateurs.trouverParEmail(authentication.getName());
        if (user.getEtablissement() == null) {
            throw new IllegalStateException("Aucune pharmacie n'est associée à cet utilisateur.");
        }
        model.addAttribute("dashboard", dashboards.pharmacien(user.getEtablissement().getId()));
        model.addAttribute("pageTitle", "Tableau de bord");
        return "pharmacie/tableau-de-bord";
    }

    @GetMapping("/pharmacie/produits-disponibles")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String produitsDisponibles(Model model) {
        model.addAttribute("stocksDisponibles", stockService.trouverDisponibles());
        model.addAttribute("pageTitle", "Produits disponibles");
        return "pharmacie/produits-disponibles";
    }

    @GetMapping("/pharmacie/mes-transferts")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String mesTransferts(Authentication authentication, Model model) {
        var user = utilisateurs.trouverParEmail(authentication.getName());
        if (user.getEtablissement() == null) {
            throw new IllegalStateException("Aucune pharmacie n'est associée à cet utilisateur.");
        }
        model.addAttribute("transferts", transfertService.afficherTransfertsPharmacie(user.getEtablissement().getId()));
        model.addAttribute("pageTitle", "Mes transferts");
        return "transferts/mes-transferts";
    }
}
