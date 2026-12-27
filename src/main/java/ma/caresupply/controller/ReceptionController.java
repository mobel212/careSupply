package ma.caresupply.controller;

import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.approvisionnement.Reception;
import ma.caresupply.model.enums.StatutReception;
import ma.caresupply.services.CommandeService;
import ma.caresupply.services.ReceptionService;
import ma.caresupply.services.UtilisateurService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/receptions")
public class ReceptionController {

    private final ReceptionService receptionService;
    private final CommandeService commandeService;
    private final UtilisateurService utilisateurService;

    public ReceptionController(ReceptionService receptionService,
                               CommandeService commandeService,
                               UtilisateurService utilisateurService) {
        this.receptionService = receptionService;
        this.commandeService = commandeService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    public String getReceptions(Model model) {
        model.addAttribute("receptions", receptionService.afficherAllReceptions());
        model.addAttribute("pageTitle", "Réceptions");
        return "reception/receptions";
    }

    @GetMapping("/en-attente")
    public String getReceptionsEnAttente(Model model) {
        model.addAttribute("receptions", receptionService.afficherReceptionsParStatut(StatutReception.EN_ATTENTE));
        model.addAttribute("statutReception", "en attente");
        model.addAttribute("pageTitle", "Réceptions en attente");
        return "reception/receptions";
    }

    @Transactional(readOnly = true)
    @GetMapping({"/ajouter", "/nouvelle"})
    public String getAjouterReceptionForm(Model model) {
        model.addAttribute("reception", new Reception());
        model.addAttribute("commandesData", buildCommandesData());
        model.addAttribute("pageTitle", "Nouvelle réception");
        return "reception/ajouterReceptionForm";
    }

    @Transactional(readOnly = true)
    @GetMapping("/ajouter-reception-de-commande/{commandeId}")
    public String getAjouterReceptionFormBasedOnCommande(@PathVariable Long commandeId, Model model) {
        model.addAttribute("reception", new Reception());
        model.addAttribute("commande", commandeService.getById(commandeId));
        model.addAttribute("commandesData", buildCommandesData());
        model.addAttribute("pageTitle", "Nouvelle réception — Commande #" + commandeId);
        return "reception/ajouterReceptionForm";
    }

    private List<CommandeData> buildCommandesData() {
        return commandeService.getListeCommandes().stream()
                .map(c -> new CommandeData(
                        c.getId(),
                        c.getFournisseur() != null ? c.getFournisseur().getNom() : null,
                        c.getDateCommande() != null ? c.getDateCommande().toString() : null,
                        c.getLignes().stream()
                                .map(l -> new LigneData(
                                        l.getId(),
                                        l.getProduit() != null ? l.getProduit().getDesignation() : "Produit",
                                        l.getQuantiteCommandee(),
                                        l.getQuantiteRecue()
                                ))
                                .toList()))
                .toList();
    }

    public record CommandeData(Long id, String fournisseurNom, String dateCommande, List<LigneData> lignes) {}
    public record LigneData(Long id, String produitNom, int quantiteCommandee, int quantiteRecue) {}

    @PostMapping({"/enregistrer", "/ajouter"})
    public String enregistrerReception(@ModelAttribute("reception") Reception reception,
                                       BindingResult result,
                                       RedirectAttributes redirectAttributes,
                                       Model model) {
        reception.setDateReception(LocalDateTime.now());
        receptionService.enregistreLignesReception(reception, result);

        if (result.hasErrors()) {
            model.addAttribute("errorMessage", "Veuillez corriger les erreurs de la réception.");
            model.addAttribute("commandesData", buildCommandesData());
            model.addAttribute("pageTitle", "Nouvelle réception");
            if (reception.getCommande() != null && reception.getCommande().getId() != null) {
                model.addAttribute("commande", commandeService.getById(reception.getCommande().getId()));
            }
            return "reception/ajouterReceptionForm";
        }
        Reception saved = receptionService.ajouterReception(reception);
        redirectAttributes.addFlashAttribute("successMessage",
                "Réception #" + saved.getId() + " enregistrée avec succès.");
        return "redirect:/receptions/" + saved.getId();
    }

    @PostMapping("/{receptionId}/valider")
    public String validerReception(@PathVariable Long receptionId,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            Utilisateur responsable = authentication != null
                    ? utilisateurService.trouverParEmail(authentication.getName()) : null;
            receptionService.validerReception(receptionId, responsable);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Réception physique validée : lots et stocks mis à jour.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/receptions/" + receptionId;
    }

    @GetMapping("/{receptionId}")
    public String receptionInfos(@PathVariable Long receptionId, Model model) {
        model.addAttribute("reception", receptionService.afficherReception(receptionId));
        model.addAttribute("pageTitle", "Réception #" + receptionId);
        return "reception/reception";
    }
}
