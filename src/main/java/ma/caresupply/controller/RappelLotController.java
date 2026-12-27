package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.qualite.RappelLot;
import ma.caresupply.services.LotService;
import ma.caresupply.services.RappelLotService;
import ma.caresupply.services.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/qualite/rappels")
@RequiredArgsConstructor
public class RappelLotController {

    private final RappelLotService rappelLotService;
    private final LotService lotService;
    private final UtilisateurService utilisateurService;

    @GetMapping
    public String afficherRappels(Model model) {
        model.addAttribute("listeRappels", rappelLotService.getAllRappels());
        model.addAttribute("pageTitle", "Rappels de lots");
        return "qualite/rappels";
    }

    @GetMapping({"/nouveau", "/nouveau.html"})
    public String afficherFormulaire(Model model) {
        model.addAttribute("rappel", new RappelLot());
        model.addAttribute("listeLots", lotService.getAllLots());
        model.addAttribute("pageTitle", "Déclarer un rappel");
        return "qualite/rappel-form";
    }

    @PostMapping("/ajouter")
    public String ajouterRappel(
            @ModelAttribute("rappel") RappelLot rappel,
            @RequestParam Long idLot,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (authentication != null) {
            Utilisateur responsable = utilisateurService.trouverParEmail(authentication.getName());
            rappel.setResponsable(responsable);
        }
        rappelLotService.ajouterRappel(rappel, idLot);
        redirectAttributes.addFlashAttribute("successMessage",
                "Rappel enregistré et lot bloqué avec succès !");
        return "redirect:/qualite/rappels";
    }
}