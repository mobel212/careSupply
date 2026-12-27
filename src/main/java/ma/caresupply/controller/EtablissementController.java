package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.dto.EtablissementForm;
import ma.caresupply.services.EtablissementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/etablissements")
public class EtablissementController {

    private final EtablissementService etablissementService;

    @GetMapping
    public String afficherEtablissements(Model model) {
        model.addAttribute("etablissements", etablissementService.getAll());
        model.addAttribute("pageTitle", "Établissements");
        return "admin/etablissements/liste";
    }

    @GetMapping("/nouveau")
    public String afficherFormulaire(Model model) {
        model.addAttribute("etablissementForm", new EtablissementForm());
        model.addAttribute("pageTitle", "Nouvel établissement");
        return "admin/etablissements/nouveau";
    }

    @PostMapping("/ajouter")
    public String ajouterEtablissement(@ModelAttribute EtablissementForm form,
                                       RedirectAttributes redirectAttributes) {
        try {
            etablissementService.creer(form);
            redirectAttributes.addFlashAttribute("successMessage", "Établissement ajouté avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/etablissements/nouveau";
        }
        return "redirect:/admin/etablissements";
    }
}
