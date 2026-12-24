package ma.caresupply.controller.dashboards;

import ma.caresupply.services.dashboards.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class QualiteDashController {
    private final DashboardService dashboards;
    public QualiteDashController(DashboardService dashboards) { this.dashboards = dashboards; }

    @GetMapping("/qualite/tableau-de-bord")
    @PreAuthorize("hasRole('RESPONSABLE_QUALITE')")
    public String tableauDeBord(Model model) {
        model.addAttribute("dashboard", dashboards.qualite());
        model.addAttribute("pageTitle", "Tableau de bord");
        return "qualite/tableau-de-bord";
    }
}
