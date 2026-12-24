package ma.caresupply.controller.dashboards;

import ma.caresupply.services.dashboards.AdminDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {
    private final AdminDashboardService dashboards;
    public AdminController(AdminDashboardService dashboards) { this.dashboards = dashboards; }

    @GetMapping("/admin/tableau-de-bord")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public String tableauDeBord(Model model) {
        model.addAttribute("dashboard", dashboards.tableauDeBord());
        model.addAttribute("pageTitle", "Tableau de bord");
        return "admin/tableau-de-bord";
    }
}
