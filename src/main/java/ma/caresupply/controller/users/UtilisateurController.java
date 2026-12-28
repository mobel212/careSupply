package ma.caresupply.controller.users;

import lombok.RequiredArgsConstructor;
import ma.caresupply.dto.UtilisateurForm;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.enums.Role;
import ma.caresupply.repository.EtablissementRepository;
import ma.caresupply.services.UtilisateurService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final EtablissementRepository etablissementRepository;

    @GetMapping
    public String afficherUtilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.trouverTous());
        model.addAttribute("pageTitle", "Gestion des utilisateurs");
        return "admin/etablissements/utilisateurs/liste";
    }

    @GetMapping("/nouveau")
    public String afficherFormulaireAjout(Model model) {
        model.addAttribute("utilisateurForm", new UtilisateurForm());
        model.addAttribute("pageTitle", "Ajouter un utilisateur");
        preparerFormulaire(model);
        return "admin/etablissements/utilisateurs/nouveau";
    }

    @PostMapping("/ajouter")
    public String ajouterUtilisateur(@ModelAttribute UtilisateurForm form, RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.ajouter(form);
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur ajouté avec succès.");
            return "redirect:/admin/utilisateurs";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/utilisateurs/nouveau";
        }
    }

    @GetMapping("/{id}/modifier")
    public String afficherFormulaireModification(@PathVariable Long id, Model model) {
        Utilisateur utilisateur = utilisateurService.trouverParId(id);

        UtilisateurForm form = new UtilisateurForm();
        form.setNom(utilisateur.getNom());
        form.setEmail(utilisateur.getEmail());
        form.setRole(utilisateur.getRole());

        if (utilisateur.getEtablissement() != null) {
            form.setEtablissementId(utilisateur.getEtablissement().getId());
        }

        model.addAttribute("utilisateurForm", form);
        model.addAttribute("id", id);
        model.addAttribute("pageTitle", "Modifier un utilisateur");
        preparerFormulaire(model);
        return "admin/etablissements/utilisateurs/modifier";
    }

    @PostMapping("/{id}/modifier")
    public String modifierUtilisateur(@PathVariable Long id, @ModelAttribute UtilisateurForm form,
                                      RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.modifier(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur modifié avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/desactiver")
    public String desactiverUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        utilisateurService.desactiver(id);
        redirectAttributes.addFlashAttribute("successMessage", "Utilisateur désactivé avec succès.");
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/activer")
    public String activerUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        utilisateurService.activer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Utilisateur réactivé avec succès.");
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimerUtilisateur(@PathVariable Long id, Authentication authentication,
                                       RedirectAttributes redirectAttributes) {
        try {
            utilisateurService.supprimer(id, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur supprimé avec succès.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Impossible de supprimer cet utilisateur car il est lié à des opérations existantes. Désactivez-le plutôt.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    private void preparerFormulaire(Model model) {
        model.addAttribute("roles", Role.values());
        model.addAttribute("etablissements", etablissementRepository.findAll());
    }
}
