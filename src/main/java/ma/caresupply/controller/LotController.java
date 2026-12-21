
package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.services.LotService;
import ma.caresupply.services.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/qualite/lots")
@RequiredArgsConstructor
public class LotController {

    private final LotService lotService;
    private final UtilisateurService utilisateurService ;

    // 1. Consulter tous les lots
    @GetMapping
    public String afficherLots(Model model) {

        model.addAttribute("listeLots", lotService.getAllLots());

        return "qualite/lots";
    }

    // 2. Consulter les lots à contrôler
    @GetMapping("/a-controler")
    public String afficherLotsAControler(Model model) {

        model.addAttribute("listeLots",
                lotService.getLotsAControler());

        return "qualite/lots-a-controler";
    }

    // 3. Consulter les détails d'un lot
    @GetMapping("/{id}")
    public String afficherDetailsLot(
            @PathVariable Long id,
            Model model) {

        model.addAttribute("lot", lotService.getLotById(id));

        return "qualite/lot-details";
    }

    // 4. Valider un lot
    @PostMapping("/{id}/valider")
    public String validerLot(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {

        Long userId = utilisateurService.trouverParAuthentication(authentication).getId();


        lotService.validerLot(id,userId);

        redirectAttributes.addFlashAttribute(
                "message", "Lot validé avec succès !");

        return "redirect:/qualite/lots/" + id;
    }

    // 5. Bloquer un lot
    @PostMapping("/{id}/bloquer")
    public String bloquerLot(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {

        Long userId = utilisateurService.trouverParAuthentication(authentication).getId();


        lotService.bloquerLot(id,userId);

        redirectAttributes.addFlashAttribute(
                "message", "Lot bloqué avec succès !");

        return "redirect:/qualite/lots/" + id;
    }

    // 6. Débloquer un lot
    @PostMapping("/{id}/debloquer")
    public String debloquerLot(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {

        Long userId = utilisateurService.trouverParAuthentication(authentication).getId();


        lotService.debloquerLot(id,userId);

        redirectAttributes.addFlashAttribute(
                "message", "Lot débloqué avec succès !");

        return "redirect:/qualite/lots/" + id;
    }
}
