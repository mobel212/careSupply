package ma.caresupply.controller;

import ma.caresupply.dto.transfert.DetailLotTransfertDTO;
import ma.caresupply.dto.transfert.ReceptionTransfertDTO;
import ma.caresupply.dto.transfert.TransfertDTO;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.transfert.DetailLotTransfert;
import ma.caresupply.model.transfert.Transfert;
import ma.caresupply.services.TransfertService;
import ma.caresupply.services.UtilisateurService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/transferts")
public class TransfertController {
    private final TransfertService transfertService;
    private final UtilisateurService utilisateurService;

    public TransfertController(TransfertService transfertService, UtilisateurService utilisateurService) {
        this.transfertService = transfertService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String afficherMesDemandes(Authentication authentication, Model model) {
        Utilisateur user = utilisateurService.trouverParEmail(authentication.getName());
        if (user.getEtablissement() == null) {
            throw new IllegalStateException("Aucune pharmacie n'est associée à cet utilisateur.");
        }
        List<Transfert> listeTransferts = transfertService.afficherTransfertsPharmacie(user.getEtablissement().getId());
        model.addAttribute("transferts", listeTransferts);
        model.addAttribute("pageTitle", "Mes transferts");
        return "transferts/mes-transferts";
    }

    @GetMapping("/nouveau")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String formulaireDemande(Model model) {
        transfertService.loadInfosForm(model);
        model.addAttribute("demande", new TransfertDTO());
        model.addAttribute("pageTitle", "Nouvelle demande de transfert");
        return "transferts/ajouterTransfertForm";
    }

    @PostMapping("/ajouter")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String enregistrerDemande(@ModelAttribute TransfertDTO demandeTransfertDTO,
                                     Model model,
                                     Authentication authentication,
                                     RedirectAttributes redirectAttributes) {
        Utilisateur user = utilisateurService.trouverParEmail(authentication.getName());
        try {
            transfertService.creerDemande(demandeTransfertDTO, user);
            redirectAttributes.addFlashAttribute("successMessage", "Demande de transfert créée avec succès.");
            return "redirect:/transferts";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            transfertService.loadInfosForm(model);
            model.addAttribute("demande", demandeTransfertDTO);
            model.addAttribute("pageTitle", "Nouvelle demande de transfert");
            return "transferts/ajouterTransfertForm";
        }
    }

    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String annulerDemande(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean isCancelled = transfertService.annulerTransfert(id);
        if (isCancelled) {
            redirectAttributes.addFlashAttribute("successMessage", "Le transfert a été annulé avec succès.");
        } else {
            redirectAttributes.addFlashAttribute("warningMessage",
                    "Impossible d'annuler ce transfert car son statut ne le permet pas.");
        }
        return "redirect:/transferts";
    }

    @GetMapping("/{id}/reception")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String afficherFormulaireReception(@PathVariable Long id, Model model) {
        model.addAttribute("transfert", transfertService.afficherTransfert(id));
        model.addAttribute("detailsLots", transfertService.afficherDetailsLotsTransfert(id));
        model.addAttribute("pageTitle", "Confirmer la réception — Transfert #" + id);
        return "transferts/confirmerReceptionForm";
    }

    @PostMapping("/{id}/confirmer-reception")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String confirmerReception(
            @PathVariable Long id,
            @RequestParam("detailLotTransfertIds") List<Long> detailIds,
            @RequestParam("quantitesRecues") List<Integer> quantites,
            @RequestParam(value = "observations", required = false) List<String> observations,
            RedirectAttributes redirectAttributes) {
        try {
            if (detailIds.size() != quantites.size()) {
                throw new IllegalArgumentException("Les informations de réception sont incomplètes.");
            }
            List<ReceptionTransfertDTO> details = new ArrayList<>();
            for (int i = 0; i < detailIds.size(); i++) {
                ReceptionTransfertDTO dto = new ReceptionTransfertDTO();
                dto.setDetailLotTransfertId(detailIds.get(i));
                dto.setQuantiteRecue(quantites.get(i));
                if (observations != null && i < observations.size()) {
                    dto.setObservation(observations.get(i));
                }
                details.add(dto);
            }
            transfertService.confirmerReception(id, details);
            redirectAttributes.addFlashAttribute("successMessage", "Réception confirmée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/transferts/" + id;
    }

    @PostMapping("/{id}/signaler-ecart")
    @PreAuthorize("hasRole('PHARMACIEN')")
    public String signalerEcart(
            @PathVariable Long id,
            @RequestParam("motif") String motif,
            @RequestParam(value = "detailLotTransfertId", required = false) Long detailLotTransfertId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            Utilisateur user = utilisateurService.trouverParEmail(authentication.getName());
            transfertService.signalerEcart(id, motif, detailLotTransfertId, user);
            redirectAttributes.addFlashAttribute("successMessage", "Écart signalé et enregistré avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/transferts/" + id;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PHARMACIEN', 'GESTIONNAIRE_DEPOT')")
    public String afficherDetailsTransfert(@PathVariable Long id, Model model) {
        model.addAttribute("transfert", transfertService.afficherTransfert(id));
        model.addAttribute("detailsLots", transfertService.afficherDetailsLotsTransfert(id));
        model.addAttribute("pageTitle", "Transfert #" + id);
        return "transferts/transfert";
    }

    @GetMapping("/{id}/traiter")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String traiterTransfert(@PathVariable Long id, Model model) {
        model.addAttribute("transfert", transfertService.afficherTransfert(id));
        model.addAttribute("detailsLots", transfertService.afficherDetailsLotsTransfert(id));
        model.addAttribute("pageTitle", "Traiter le transfert #" + id);
        return "transferts/transfert";
    }

    @GetMapping("/demandes")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String demandesRecuesParDepot(Authentication authentication, Model model) {
        Utilisateur user = utilisateurService.trouverParEmail(authentication.getName());
        if (user.getEtablissement() == null) {
            throw new IllegalStateException("Aucun dépôt n'est associé à cet utilisateur.");
        }
        List<Transfert> listeDemandes = transfertService.afficherDemandesDepot(user.getEtablissement().getId());
        model.addAttribute("demandes", listeDemandes);
        model.addAttribute("pageTitle", "Demandes de transfert");
        return "transferts/demandesDepot";
    }

    @PostMapping("/{id}/valider")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String validerDemande(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transfertService.validerTransfert(id);
            redirectAttributes.addFlashAttribute("successMessage", "Demande acceptée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/transferts/" + id;
    }

    @PostMapping("/{id}/refuser")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String refuserDemande(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transfertService.refuserTransfert(id);
            redirectAttributes.addFlashAttribute("successMessage", "Demande refusée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/transferts/" + id;
    }

    @GetMapping("/{id}/preparation")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String afficherFormulairePreparation(@PathVariable Long id, Model model) {
        Transfert transfert = transfertService.afficherTransfert(id);
        model.addAttribute("transfert", transfert);
        model.addAttribute("lignesDemande", transfert.getLignes());
        transfertService.loadInfosPreparation(id, model);
        List<DetailLotTransfert> details = transfertService.afficherDetailsLotsTransfert(id);
        Map<Long, Integer> quantitesPreparees = new HashMap<>();
        for (DetailLotTransfert detail : details) {
            quantitesPreparees.put(detail.getLot().getId(), detail.getQuantiteExpediee());
        }
        model.addAttribute("detailsLots", details);
        model.addAttribute("quantitesPreparees", quantitesPreparees);
        model.addAttribute("pageTitle", "Préparation du transfert #" + id);
        return "transferts/preparationTransfertForm";
    }

    @PostMapping("/{id}/preparer")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String preparerTransfert(
            @PathVariable Long id,
            @RequestParam(value = "lotIds", required = false) List<Long> lotIds,
            @RequestParam(value = "quantitesExpediees", required = false) List<Integer> quantites,
            RedirectAttributes redirectAttributes) {
        try {
            if (lotIds == null || quantites == null || lotIds.size() != quantites.size()) {
                throw new IllegalArgumentException("Les informations des lots sont incomplètes.");
            }
            List<DetailLotTransfertDTO> details = new ArrayList<>();
            for (int i = 0; i < lotIds.size(); i++) {
                DetailLotTransfertDTO dto = new DetailLotTransfertDTO();
                dto.setLotId(lotIds.get(i));
                dto.setQuantiteExpediee(quantites.get(i));
                details.add(dto);
            }
            transfertService.modifierPreparation(id, details);
            redirectAttributes.addFlashAttribute("successMessage", "Préparation enregistrée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/transferts/" + id;
    }

    @PostMapping("/{id}/expedier")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String expedierTransfert(@PathVariable Long id,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        try {
            Utilisateur user = utilisateurService.trouverParEmail(authentication.getName());
            transfertService.expedierTransfert(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Transfert expédié avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/transferts/" + id;
    }
}
