package ma.caresupply.controller;

import ma.caresupply.services.CompteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/mon-compte")
public class CompteController {
    private final CompteService compteService;

    public CompteController(CompteService compteService) {
        this.compteService = compteService;
    }

    @GetMapping({"", "/profil"})
    public String profil(Authentication authentication, Model model) {
        model.addAttribute("compte", compteService.compteDe(authentication.getName()));
        model.addAttribute("ongletCompte", "profil");
        model.addAttribute("pageTitle", "Mon compte");
        return "compte/mon-compte";
    }

    @GetMapping("/etablissement")
    public String etablissement(Authentication authentication, Model model) {
        model.addAttribute("compte", compteService.compteDe(authentication.getName()));
        model.addAttribute("ongletCompte", "etablissement");
        model.addAttribute("pageTitle", "Mon établissement");
        return "compte/mon-compte";
    }
}
