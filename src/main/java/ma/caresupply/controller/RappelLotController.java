package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.qualite.RappelLot;
import ma.caresupply.services.LotService;
import ma.caresupply.services.RappelLotService;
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

    // 1. Consulter les rappels
    @GetMapping
    public String afficherRappels(Model model) {
        model.addAttribute("listeRappels", rappelLotService.getAllRappels());
        return "qualite/rappels";
    }

    // 2. Afficher le formulaire d'un nouveau.html rappel
    @GetMapping("/nouveau.html")
    public String afficherFormulaire(Model model) {
        model.addAttribute("rappel", new RappelLot());
        model.addAttribute("listeLots", lotService.getAllLots());
        return "qualite/rappel-form";
    }

    // 3. Ajouter un rappel
    @PostMapping("/ajouter")
    public String ajouterRappel(
            @ModelAttribute("rappel") RappelLot rappel,
            @RequestParam Long idLot,
            RedirectAttributes redirectAttributes) {

        rappelLotService.ajouterRappel(rappel, idLot);

        redirectAttributes.addFlashAttribute(
                "message", "Rappel enregistré et lot bloqué avec succès !"
        );

        return "redirect:/qualite/rappels";
    }
}