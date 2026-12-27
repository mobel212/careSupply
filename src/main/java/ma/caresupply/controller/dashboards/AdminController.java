package ma.caresupply.controller.dashboards;

import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.services.FournisseurService;
import ma.caresupply.services.dashboards.AdminDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {
    private final AdminDashboardService dashboards;
    private final FournisseurService fournisseurService;

    public AdminController(AdminDashboardService dashboards, FournisseurService fournisseurService) {
        this.dashboards = dashboards;
        this.fournisseurService = fournisseurService;
    }

    @GetMapping("/admin/tableau-de-bord")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public String tableauDeBord(Model model) {
        model.addAttribute("dashboard", dashboards.tableauDeBord());
        model.addAttribute("pageTitle", "Tableau de bord");
        return "admin/tableau-de-bord";
    }

    @GetMapping("/admin/fournisseurs")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public String listerFournisseurs(Model model) {
        model.addAttribute("listeFournisseurs", fournisseurService.getListeFournisseurs());
        model.addAttribute("pageTitle", "Fournisseurs");
        return "fournisseur/fournisseurs";
    }

    @PostMapping("/admin/fournisseurs/ajouter")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public String ajouterFournisseur(@ModelAttribute Fournisseur fournisseur, RedirectAttributes redirectAttributes) {
        if (fournisseur.getNom() == null || fournisseur.getNom().isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Le nom du fournisseur est obligatoire.");
            return "redirect:/admin/fournisseurs";
        }
        fournisseurService.saveFournisseur(fournisseur);
        redirectAttributes.addFlashAttribute("successMessage", "Fournisseur ajouté avec succès.");
        return "redirect:/admin/fournisseurs";
    }
}
