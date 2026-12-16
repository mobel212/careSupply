package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.qualite.ControleQualite;
import ma.caresupply.services.ControleQualiteService;
import ma.caresupply.services.LotService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/qualite/controles")
@RequiredArgsConstructor
public class ControleQualiteController {

    private final ControleQualiteService controleQualiteService;
    private final LotService lotService;

    // 1. Afficher le formulaire d'un nouveau.html contrôle
    @GetMapping("/nouveau.html")
    public String afficherFormulaire(Model model) {

        model.addAttribute("controle", new ControleQualite());
        model.addAttribute("listeLots", lotService.getAllLots());

        return "qualite/controle-form";
    }

    // 2. Ajouter un contrôle qualité
    @PostMapping("/ajouter")
    public String ajouterControle(
            @ModelAttribute("controle") ControleQualite controle,
            @RequestParam Long lotId,
            RedirectAttributes redirectAttributes) {

        controleQualiteService.ajouterControle(controle, lotId);

        redirectAttributes.addFlashAttribute(
                "message", "Contrôle qualité ajouté avec succès !"
        );

        return "redirect:/qualite/lots";
    }
}