package ma.caresupply.controller;

import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.approvisionnement.LigneCommande;
import ma.caresupply.model.enums.statutCommande;
import ma.caresupply.services.CommandeService;
import ma.caresupply.services.ProduitService;
import org.springframework.stereotype.Controller;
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


    public CommandeController(CommandeService commandeService, ProduitService produitService) {
        this.commandeService = commandeService;
        this.produitService = produitService;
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

        // 1. Remplir le lien bidirectionnel avant la validation métier
        if (commande.getLignes() != null) {
            commande.getLignes().forEach(l -> l.setCommande(commande));
        }

        // 2. Validation complémentaire : au moins une ligne valide
        if (commande.getLignes() == null || commande.getLignes().isEmpty()) {
            result.reject("commande.lignes.vide",
                    "La commande doit contenir au moins une ligne.");
        } else {
            for (int i = 0; i < commande.getLignes().size(); i++) {
                LigneCommande ligne = commande.getLignes().get(i);
                if (ligne.getProduit() == null || ligne.getProduit().getId() == null) {
                    result.rejectValue("lignes[" + i + "].produit",
                            "commande.ligne.produit.requis",
                            "Le produit est obligatoire.");
                }
                if (ligne.getQuantiteCommandee() <= 0) {
                    result.rejectValue("lignes[" + i + "].quantiteCommandee",
                            "commande.ligne.quantite.invalide",
                            "La quantité doit être supérieure à zéro.");
                }
                if (ligne.getPrixUnitaire() == null
                        || ligne.getPrixUnitaire().signum() < 0) {
                    result.rejectValue("lignes[" + i + "].prixUnitaire",
                            "commande.ligne.prix.invalide",
                            "Le prix unitaire doit être positif ou nul.");
                }
            }
        }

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

    @GetMapping("/{id}")
    public String infosCommande(@PathVariable Long id , Model model){
        model.addAttribute("commande" ,
                commandeService.getById(id));
        return "commande/commande";
    }

    @PostMapping("/annuler/{id}")
    public String annuler(@PathVariable Long id) {
        commandeService.annulerById(id);
        return "redirect:/books";
    }
}
