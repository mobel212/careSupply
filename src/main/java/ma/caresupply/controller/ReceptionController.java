package ma.caresupply.controller;

import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.approvisionnement.LigneReception;
import ma.caresupply.model.approvisionnement.Reception;
import ma.caresupply.model.enums.StatutCommande;
import ma.caresupply.model.enums.StatutReception;
import ma.caresupply.repository.ReceptionRepository;
import ma.caresupply.services.CommandeService;
import ma.caresupply.services.ReceptionService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLOutput;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/receptions")
public class ReceptionController {

    private final ReceptionService receptionService ;
    private final CommandeService commandeService ;

    public ReceptionController(ReceptionService receptionService, CommandeService commandeService) {
        this.receptionService = receptionService;
        this.commandeService = commandeService;
    }

    @GetMapping
    public String getReceptions(Model model){
        model.addAttribute("receptions" ,receptionService.afficherAllReceptions() );

        return "reception/receptions";
    }

    @GetMapping("/en-attente")
    public String getReceptionsEnAttente(Model model){
        model.addAttribute("receptions" , receptionService.afficherReceptionsParStatut(StatutReception.EN_ATTENTE));
        model.addAttribute("statutReception" , "en attente");
        return "reception/receptions";
    }

    @Transactional(readOnly = true)
    @GetMapping("/ajouter")
    public String getAjouterReceptionForm(Model model) {
        model.addAttribute("commandesData", buildCommandesData());
        return "reception/ajouterReceptionForm";
    }

    @Transactional(readOnly = true)
    @GetMapping("/ajouter-reception-de-commande/{commandeId}")
    public String getAjouterReceptionFormBasedOnCommande(@PathVariable Long commandeId, Model model) {
        model.addAttribute("commande", commandeService.getById(commandeId));
        model.addAttribute("commandesData", buildCommandesData());
        return "reception/ajouterReceptionForm";
    }

    @Transactional(readOnly = true)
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
                                        l.getQuantiteCommandee() ,
                                        l.getQuantiteRecue()
                                ))
                                .toList()))
                .toList();
    }

    public record CommandeData(Long id, String fournisseurNom, String dateCommande, List<LigneData> lignes) {}
    public record LigneData(Long id, String produitNom, int quantiteCommandee , int quantiteRecue) {}
    @PostMapping("/enregistrer")
    public String enregistrerReception(@ModelAttribute("reception") Reception reception,
                                       BindingResult result,
                                       Model model){
        reception.setDateReception(LocalDate.now().atStartOfDay());
        reception.setStatut(StatutReception.PARTIELLE);

        receptionService.enregistreLignesReception(reception , result);

        // 3. Si erreurs : recharger les listes et revenir au formulaire
        if (result.hasErrors()) {
            System.out.println(result.toString());

            getAjouterReceptionFormBasedOnCommande(reception.getCommande().getId() , model);
            return "reception/ajouterReceptionForm";
        }
        receptionService.ajouterReception(reception);
        commandeService.changerStatutCommande(reception.getCommande().getId() , StatutCommande.PARTIELLEMENT_LIVREE);
        return "redirect:/receptions";
    }


    @GetMapping("/{receptionId}")
    public String receptionInfos(@PathVariable Long receptionId , Model model){

        model.addAttribute("reception" , receptionService.afficherReception(receptionId));
        return "reception/reception";
    }


}
