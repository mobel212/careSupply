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
        model.addAttribute("fournisseurs" , commandeService.getListeFournisseurs());
        model.addAttribute("depots" , commandeService.getListeDepots());
        model.addAttribute("produits" , produitService.getListeMedicaments()) ;
        return "commande/commandeform";
    }

    @PostMapping("ajouter")
    public String ajouterCommande(@ModelAttribute("commande") Commande commande,
                                  BindingResult result ,Model model){

        commandeService.enregistrerLignesCommandes(commande , result);

        // 3. Si erreurs : recharger les listes et revenir au formulaire
        if (result.hasErrors()) {
            nouvelleCommande(model);
            return "commande/commandeform";
        }

        commande.setDateCommande(LocalDate.now());
        commande.setStatut(StatutCommande.EN_ATTENTE);
        //Utilisateur user = get the user from session after auth
        //commande.setAcheteur(user);
        commandeService.save(commande);
        return "redirect:/commandes";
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
