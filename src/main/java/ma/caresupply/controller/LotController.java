package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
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
    private final UtilisateurService utilisateurService;

    @GetMapping
    public String afficherLots(Model model) {
        model.addAttribute("listeLots", lotService.getAllLots());
        model.addAttribute("pageTitle", "Tous les lots");
        return "qualite/lots";
    }

    @GetMapping("/a-controler")
    public String afficherLotsAControler(Model model) {
        model.addAttribute("listeLots", lotService.getLotsAControler());
        model.addAttribute("pageTitle", "Lots à contrôler");
        return "qualite/lots-a-controler";
    }

    @GetMapping("/{id}")
    public String afficherDetailsLot(@PathVariable Long id, Model model) {
        model.addAttribute("lot", lotService.getLotById(id));
        model.addAttribute("pageTitle", "Détails du lot #" + id);
        return "qualite/lot-details";
    }

    @PostMapping("/{id}/valider")
    public String validerLot(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        Long userId = utilisateurService.trouverParAuthentication(authentication).getId();
        lotService.validerLot(id, userId);
        redirectAttributes.addFlashAttribute("successMessage", "Lot validé avec succès !");
        return "redirect:/qualite/lots/" + id;
    }

    @PostMapping("/{id}/bloquer")
    public String bloquerLot(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        Long userId = utilisateurService.trouverParAuthentication(authentication).getId();
        lotService.bloquerLot(id, userId);
        redirectAttributes.addFlashAttribute("successMessage", "Lot bloqué avec succès !");
        return "redirect:/qualite/lots/" + id;
    }

    @PostMapping("/{id}/debloquer")
    public String debloquerLot(@PathVariable Long id,
                               RedirectAttributes redirectAttributes,
                               Authentication authentication) {
        Long userId = utilisateurService.trouverParAuthentication(authentication).getId();
        lotService.debloquerLot(id, userId);
        redirectAttributes.addFlashAttribute("successMessage", "Lot débloqué avec succès !");
        return "redirect:/qualite/lots/" + id;
    }
}
