package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.services.AlerteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alertes-reapprovisionnement")
@RequiredArgsConstructor
public class AlerteController {
    private final AlerteService alerteService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ACHETEUR', 'GESTIONNAIRE_DEPOT')")
    public String afficherAlertes(Model model) {
        model.addAttribute("alertes", alerteService.trouverToutes());
        model.addAttribute("pageTitle", "Alertes de réapprovisionnement");
        return "alertes/liste";
    }

    @PostMapping("/actualiser")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'GESTIONNAIRE_DEPOT')")
    public String actualiserAlertes(RedirectAttributes redirectAttributes) {
        int creees = alerteService.synchroniserAlertes();
        redirectAttributes.addFlashAttribute("successMessage",
                creees > 0 ? creees + " nouvelle(s) alerte(s) détectée(s)."
                        : "Alertes synchronisées. Aucune nouvelle rupture détectée.");
        return "redirect:/alertes-reapprovisionnement";
    }

    @PostMapping("/{id}/traiter")
    @PreAuthorize("hasAnyRole('ACHETEUR', 'GESTIONNAIRE_DEPOT')")
    public String traiterAlerte(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        alerteService.marquerTraitee(id);
        redirectAttributes.addFlashAttribute("successMessage", "Alerte marquée comme traitée.");
        return "redirect:/alertes-reapprovisionnement";
    }
}
