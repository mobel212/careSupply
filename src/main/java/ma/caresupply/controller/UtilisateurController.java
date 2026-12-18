
package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.dto.UtilisateurForm;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.enums.Role;
import ma.caresupply.services.UtilisateurService;
import ma.caresupply.repository.EtablissementRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final EtablissementRepository etablissementRepository;

    @GetMapping
    public String afficherUtilisateurs(Model model) {
        model.addAttribute("utilisateurs",
                utilisateurService.trouverTous());
        return "admin/etablissements/utilisateurs/liste";
    }

    @GetMapping("/nouveau")
    public String afficherFormulaireAjout(Model model) {
        model.addAttribute("utilisateurForm", new UtilisateurForm());
        preparerFormulaire(model);
        return "admin/etablissements/utilisateurs/nouveau";
    }

    @PostMapping("/ajouter")
    public String ajouterUtilisateur(
            @ModelAttribute UtilisateurForm form) {
        utilisateurService.ajouter(form);
        return "redirect:/admin/utilisateurs";
    }

    @GetMapping("/{id}/modifier")
    public String afficherFormulaireModification(
            @PathVariable Long id, Model model) {

        Utilisateur utilisateur = utilisateurService.trouverParId(id);

        UtilisateurForm form = new UtilisateurForm();
        form.setNom(utilisateur.getNom());
        form.setEmail(utilisateur.getEmail());
        form.setRole(utilisateur.getRole());

        if (utilisateur.getEtablissement() != null) {
            form.setEtablissementId(
                    utilisateur.getEtablissement().getId());
        }

        model.addAttribute("utilisateurForm", form);
        model.addAttribute("id", id);

        preparerFormulaire(model);

        return "admin/etablissements/utilisateurs/modifier";
    }

    @PostMapping("/{id}/modifier")
    public String modifierUtilisateur(
            @PathVariable Long id,
            @ModelAttribute UtilisateurForm form) {

        utilisateurService.modifier(id, form);
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/desactiver")
    public String desactiverUtilisateur(@PathVariable Long id) {
        utilisateurService.desactiver(id);
        return "redirect:/admin/utilisateurs";
    }

    private void preparerFormulaire(Model model) {
        model.addAttribute("roles", Role.values());
        model.addAttribute("etablissements",
                etablissementRepository.findAll());
    }
}
