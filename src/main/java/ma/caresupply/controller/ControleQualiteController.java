package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.qualite.ControleQualite;
import ma.caresupply.services.ControleQualiteService;
import ma.caresupply.services.LotService;
import ma.caresupply.services.UtilisateurService;
import org.springframework.security.core.Authentication;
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
    private final UtilisateurService utilisateurService;

    @GetMapping("/nouveau.html")
    public String afficherFormulaire(Model model) {

        model.addAttribute("controle", new ControleQualite());
        model.addAttribute("listeLots", lotService.getAllLots());

        return "qualite/controle-form";
    }

    @PostMapping("/ajouter")
    public String ajouterControle(
            @ModelAttribute("controle") ControleQualite controle,
            @RequestParam Long lotId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        Utilisateur utilisateur =
                utilisateurService.trouverParEmail(authentication.getName());

        controle.setControleur(utilisateur);

        controleQualiteService.ajouterControle(controle, lotId);

        redirectAttributes.addFlashAttribute(
                "message",
                "Contrôle qualité ajouté avec succès !"
        );

        return "redirect:/qualite/lots";
    }
}