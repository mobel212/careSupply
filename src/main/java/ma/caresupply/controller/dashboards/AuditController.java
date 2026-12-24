package ma.caresupply.controller.dashboards;

import ma.caresupply.services.dashboards.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuditController {
    private final DashboardService dashboards;
    public AuditController(DashboardService dashboards) { this.dashboards = dashboards; }

    @GetMapping("/audit/tableau-de-bord")
    @PreAuthorize("hasRole('AUDITEUR')")
    public String tableauDeBord(Model model) {
        model.addAttribute("dashboard", dashboards.auditeur());
        model.addAttribute("pageTitle", "Tableau de bord");
        return "audit/tableau-de-bord";
    }
}
