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

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/etablissements")
public class EtablissementController {

    private final EtablissementService etablissementService;

    // liste des etablissements
    @GetMapping
    public String afficherEtablissements(Model model){

        model.addAttribute("etablissements",etablissementService.getAll());

        return "/admin/etablissements/liste";
    }

    // form de creation
    @GetMapping("/nouveau")
    public String afficherFormulaire(Model model){
        model.addAttribute("etablissementForm", new EtablissementForm());
        return "admin/etablissements/nouveau.html";
    }

    // enregistrer un etablissement
    @PostMapping("/ajouter")
    public String ajouterEtablissement(@ModelAttribute EtablissementForm form){
        etablissementService.creer(form);
        return "redirect:/admin/etablissements";
    }
}
