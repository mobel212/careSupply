package ma.caresupply.controller;

import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.services.FournisseurService;
import org.springframework.beans.factory.annotation.Autowired;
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
    public FournisseurController(FournisseurService fournisseurService){this.fournisseurService = fournisseurService;}

    //afficher les fournisseurs
    @GetMapping
    public String afficherFournisseurs(Model model) {
        model.addAttribute("listeFournisseurs", fournisseurService.getListeFournisseurs());
        return "fournisseur/fournisseurs";
    }
    // Afficher le formulaire d'ajout
    @GetMapping("/nouveau.html")
    public String afficherFormulaire(Model model){
        model.addAttribute("fournisseur",new Fournisseur());
        return "fournisseur/fournisseurform";
    }
    //Ajouter un fournisseur
    @PostMapping("/ajouter")
    public String ajouterFournisseur(@ModelAttribute("fournisseur") Fournisseur fournisseur , BindingResult result , RedirectAttributes redirectAttributes){
        // Vérification du nom
        if(fournisseur.getNom() == null || fournisseur.getNom().isBlank()){
            result.rejectValue("nom",
                    "fournisseur.nom.requis",
                    "Le nom du fournisseur est obligatoire.");
        }
        // S'il existe des erreurs, revenir au formulaire
        if(result.hasErrors()){
            return "fournisseur/fournisseurform";
        }
        fournisseurService.saveFournisseur(fournisseur);
        redirectAttributes.addFlashAttribute("success","Fournisseur ajouté avec succès.");

        return "redirect:/fournisseurs";
    }

    // Afficher les détails d'un fournisseur
    @GetMapping("/{id}")
    public String infosFournisseur(@PathVariable Long id , Model model){
        model.addAttribute("fournisseur", fournisseurService.getById(id));
        return "fournisseur/fournisseur";
    }
    // Afficher le formulaire de modification
    @GetMapping("/modifier/{id}")
    public String formulaireModification(@PathVariable Long id , Model model){
        model.addAttribute("fournisseur", fournisseurService.getById(id));
        return "fournisseur/fournisseurform";
    }
    // Modifier un fournisseur
    @PostMapping("/modifier/{id}")
    public String modifierFournisseur( @PathVariable Long id , @ModelAttribute("fournisseur") Fournisseur fournisseurForm , BindingResult result , RedirectAttributes redirectAttributes ){
        if(fournisseurForm.getNom() == null || fournisseurForm.getNom().isBlank()){
            result.rejectValue("nom", "fournisseur.nom.requis", "Le nom du fournisseur est obligatoire.");
        }
        if(result.hasErrors()){
            return "fournisseur/fournisseurform";
        }
        // Récupérer le fournisseur existant
        Fournisseur fournisseur = fournisseurService.getById(id);
        // Mettre à jour ses informations
        fournisseur.setNom(fournisseurForm.getNom());
        fournisseur.setAdresse(fournisseurForm.getAdresse());
        fournisseur.setTelephone(fournisseurForm.getTelephone());
        fournisseur.setEmail(fournisseurForm.getEmail());

        fournisseurService.saveFournisseur(fournisseur);

        redirectAttributes.addFlashAttribute( "success", "Fournisseur modifié avec succès.");

        return "redirect:/fournisseurs";
    }

    //  Supprimer un fournisseur
    @PostMapping("/supprimer/{id}")
    public String supprimerFournisseur(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        fournisseurService.deleteById(id);

        redirectAttributes.addFlashAttribute("success", "Fournisseur supprimé avec succès.");

        return "redirect:/fournisseurs";
    }

}
