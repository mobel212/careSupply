package ma.caresupply.controller;

import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.approvisionnement.LigneCommande;
import ma.caresupply.model.enums.statutCommande;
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
import java.util.ArrayList;
import java.util.List;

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
        commande.setStatut(statutCommande.EN_ATTENTE);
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
    public String annuler(@PathVariable Long id) {
        commandeService.annulerById(id);
        return "redirect:/books";
    }
}
