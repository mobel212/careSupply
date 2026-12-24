package ma.caresupply.controller.dashboards;

import ma.caresupply.services.dashboards.AcheteurDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AcheteurDashboardController {
    private final AcheteurDashboardService dashboards;
    public AcheteurDashboardController(AcheteurDashboardService dashboards) { this.dashboards = dashboards; }

    @GetMapping("/acheteur/tableau-de-bord")
    @PreAuthorize("hasRole('ACHETEUR')")
    public String tableauDeBord(Model model) {
        model.addAttribute("dashboard", dashboards.tableauDeBord());
        model.addAttribute("pageTitle", "Tableau de bord");
        return "acheteur/tableau-de-bord";
    }
}
