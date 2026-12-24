package ma.caresupply.controller;

import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.enums.StatutCommande;
import ma.caresupply.services.CommandeService;
import ma.caresupply.services.ProduitService;
import ma.caresupply.services.ReceptionService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/commandes")
public class CommandeController {
    private final CommandeService commandeService ;
    private final ProduitService produitService ;
    private final ReceptionService receptionService;


    public CommandeController(CommandeService commandeService, ProduitService produitService, ReceptionService receptionService) {
        this.commandeService = commandeService;
        this.produitService = produitService;
        this.receptionService = receptionService;
    }

    @GetMapping
    public String afficherCommandes(Model model){
        model.addAttribute("listeCommandes" , commandeService.getListeCommandes());
        return "commande/commandes";
    }

    @GetMapping("/nouvelle")
    public String nouvelleCommande(Model model){
        model.addAttribute("commande", new Commande());
        chargerReferentiels(model);
        model.addAttribute("pageTitle", "Nouvelle commande");
        model.addAttribute("formAction", "/commandes/ajouter");
        return "commande/commandeform";
    }

    private void chargerReferentiels(Model model) {
        model.addAttribute("fournisseurs" , commandeService.getListeFournisseurs());
        model.addAttribute("depots" , commandeService.getListeDepots());
        model.addAttribute("produits" , produitService.getListeMedicaments()) ;
    }

    @PostMapping("ajouter")
    public String ajouterCommande(@ModelAttribute("commande") Commande commande,
                                  BindingResult result ,Model model){

        Commande commandeCalculee = commandeService.preparerCommande(commande, null, result);

        // 3. Si erreurs : recharger les listes et revenir au formulaire
        if (result.hasErrors()) {
            chargerReferentiels(model);
            chargerPrixAffichage(commande, null);
            model.addAttribute("commande", commande);
            model.addAttribute("pageTitle", "Nouvelle commande");
            model.addAttribute("formAction", "/commandes/ajouter");
            return "commande/commandeform";
        }

        commandeCalculee.setDateCommande(LocalDate.now());
        commandeCalculee.setStatut(StatutCommande.EN_ATTENTE);
        //Utilisateur user = get the user from session after auth
        //commande.setAcheteur(user);
        commandeService.save(commandeCalculee);
        return "redirect:/commandes";
    }

    @GetMapping("/{id}/modifier")
    public String modifierCommande(@PathVariable Long id, Model model) {
        Commande commande = commandeService.getById(id);
        if (commande.getStatut() != StatutCommande.EN_ATTENTE && commande.getStatut() != StatutCommande.EN_COURS)
            return "redirect:/commandes/" + id;
        model.addAttribute("commande", commande);
        chargerReferentiels(model);
        model.addAttribute("pageTitle", "Modifier la commande");
        model.addAttribute("formAction", "/commandes/" + id + "/modifier");
        return "commande/commandeform";
    }

    @PostMapping("/{id}/modifier")
    public String enregistrerModification(@PathVariable Long id,
            @ModelAttribute("commande") Commande soumise, BindingResult result, Model model) {
        Commande existante = commandeService.getById(id);
        if (existante.getStatut() != StatutCommande.EN_ATTENTE && existante.getStatut() != StatutCommande.EN_COURS)
            return "redirect:/commandes/" + id;
        Commande calculee = commandeService.preparerCommande(soumise, existante, result);
        if (result.hasErrors()) {
            soumise.setId(id);
            chargerPrixAffichage(soumise, existante);
            model.addAttribute("commande", soumise);
            chargerReferentiels(model);
            model.addAttribute("pageTitle", "Modifier la commande");
            model.addAttribute("formAction", "/commandes/" + id + "/modifier");
            return "commande/commandeform";
        }
        commandeService.save(calculee);
        return "redirect:/commandes/" + id;
    }

    private void chargerPrixAffichage(Commande soumise, Commande existante) {
        if (soumise.getLignes() == null) return;
        for (var ligne : soumise.getLignes()) {
            if (ligne.getProduit() == null || ligne.getProduit().getId() == null) {
                ligne.setPrixUnitaire(java.math.BigDecimal.ZERO.setScale(2));
                continue;
            }
            var ancienne = existante == null || ligne.getId() == null ? null : existante.getLignes().stream()
                    .filter(candidate -> ligne.getId().equals(candidate.getId()))
                    .findFirst().orElse(null);
            boolean memeProduit = ancienne != null && ancienne.getProduit() != null
                    && ligne.getProduit().getId().equals(ancienne.getProduit().getId());
            if (memeProduit) ligne.setPrixUnitaire(ancienne.getPrixUnitaire());
            else ligne.setPrixUnitaire(ligne.getProduit().getPrix());
        }
    }


    @Transactional(readOnly = true)
    @GetMapping("/{id}")
    public String infosCommande(@PathVariable Long id , Model model){
        model.addAttribute("commande" ,
                commandeService.getById(id));
//        model.addAttribute("receptions" , receptionService.afficherReceptionsParCommande(id));
        return "commande/commande";
    }

    @PostMapping("/annuler/{id}")
    public String annuler(@PathVariable Long id , RedirectAttributes redirectAttributes) {
        boolean isCancelled = commandeService.annulerById(id);
        if (isCancelled) {
            redirectAttributes.addFlashAttribute("successMessage", "La commande a été annulée avec succès.");
        } else {
            redirectAttributes.addFlashAttribute("warningMessage", "Impossible d'annuler cette commande car son statut ne le permet pas.");
        }
        return "redirect:/commandes";
    }
}
