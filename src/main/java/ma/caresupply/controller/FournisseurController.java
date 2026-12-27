package ma.caresupply.controller;

import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.services.FournisseurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/fournisseurs")
public class FournisseurController {
    public final FournisseurService fournisseurService;

    @Autowired
    public FournisseurController(FournisseurService fournisseurService) {
        this.fournisseurService = fournisseurService;
    }

    @GetMapping
    public String afficherFournisseurs(Model model) {
        model.addAttribute("listeFournisseurs", fournisseurService.getListeFournisseurs());
        model.addAttribute("pageTitle", "Fournisseurs");
        return "fournisseur/fournisseurs";
    }

    @GetMapping({"/nouveau", "/nouveau.html"})
    public String afficherFormulaire(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        model.addAttribute("pageTitle", "Nouveau fournisseur");
        return "fournisseur/fournisseurform";
    }

    @PostMapping("/ajouter")
    public String ajouterFournisseur(@ModelAttribute("fournisseur") Fournisseur fournisseur,
                                     BindingResult result,
                                     RedirectAttributes redirectAttributes,
                                     Model model) {
        if (fournisseur.getNom() == null || fournisseur.getNom().isBlank()) {
            result.rejectValue("nom", "fournisseur.nom.requis", "Le nom du fournisseur est obligatoire.");
        }
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Nouveau fournisseur");
            return "fournisseur/fournisseurform";
        }
        fournisseurService.saveFournisseur(fournisseur);
        redirectAttributes.addFlashAttribute("successMessage", "Fournisseur ajouté avec succès.");
        return "redirect:/fournisseurs";
    }

    @GetMapping("/{id}")
    public String infosFournisseur(@PathVariable Long id, Model model) {
        model.addAttribute("fournisseur", fournisseurService.getById(id));
        model.addAttribute("pageTitle", "Détail du fournisseur");
        return "fournisseur/fournisseur";
    }

    @GetMapping("/modifier/{id}")
    public String formulaireModification(@PathVariable Long id, Model model) {
        model.addAttribute("fournisseur", fournisseurService.getById(id));
        model.addAttribute("pageTitle", "Modifier le fournisseur");
        return "fournisseur/fournisseurform";
    }

    @PostMapping("/modifier/{id}")
    public String modifierFournisseur(@PathVariable Long id,
                                      @ModelAttribute("fournisseur") Fournisseur fournisseurForm,
                                      BindingResult result,
                                      RedirectAttributes redirectAttributes,
                                      Model model) {
        if (fournisseurForm.getNom() == null || fournisseurForm.getNom().isBlank()) {
            result.rejectValue("nom", "fournisseur.nom.requis", "Le nom du fournisseur est obligatoire.");
        }
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Modifier le fournisseur");
            return "fournisseur/fournisseurform";
        }
        Fournisseur fournisseur = fournisseurService.getById(id);
        fournisseur.setNom(fournisseurForm.getNom());
        fournisseur.setAdresse(fournisseurForm.getAdresse());
        fournisseur.setTelephone(fournisseurForm.getTelephone());
        fournisseur.setEmail(fournisseurForm.getEmail());

        fournisseurService.saveFournisseur(fournisseur);
        redirectAttributes.addFlashAttribute("successMessage", "Fournisseur modifié avec succès.");
        return "redirect:/fournisseurs";
    }

    @PostMapping("/supprimer/{id}")
    public String supprimerFournisseur(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            fournisseurService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Fournisseur supprimé avec succès.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Impossible de supprimer ce fournisseur car il est lié à des commandes existantes.");
        }
        return "redirect:/fournisseurs";
    }
}
