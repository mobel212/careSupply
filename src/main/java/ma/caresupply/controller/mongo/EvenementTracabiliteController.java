package ma.caresupply.controller.mongo;

import ma.caresupply.model.acteurs.Etablissement;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.mongo.EvenementTracabilite;
import ma.caresupply.services.UtilisateurService;
import ma.caresupply.services.mongo.EvenementTracabiliteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping("/audit/operations")
@Controller
public class EvenementTracabiliteController {
    private final UtilisateurService utilisateurService;
    private final EvenementTracabiliteService evenementTracabiliteService ;

    public EvenementTracabiliteController(UtilisateurService utilisateurService, EvenementTracabiliteService evenementTracabiliteService) {
        this.utilisateurService = utilisateurService;
        this.evenementTracabiliteService = evenementTracabiliteService;
    }

    @GetMapping
    public String afficherOperations(Model model, Authentication authentication){
        String email = authentication.getName();
        Utilisateur user =  utilisateurService.trouverParEmail(email);

        List<EvenementTracabilite> operationsParSource = evenementTracabiliteService.trouverTousPourSource(user.getEtablissement().getId());
        List<EvenementTracabilite> operationsParDest = evenementTracabiliteService.trouverTousPourDestination(user.getEtablissement().getId());

        model.addAttribute("operationsParSource" , operationsParSource);
        model.addAttribute("operationsParDest" , operationsParDest);


        return "/audit/operations";
    }

    @GetMapping("/{referenceOperation}")
    public String afficherDetailsOperation(
            @PathVariable String referenceOperation,
            Model model){

        List<EvenementTracabilite> listeEvents =
                evenementTracabiliteService.trouverParOperation(referenceOperation);
        model.addAttribute("evenements" , listeEvents);
        model.addAttribute("referenceOperation" , referenceOperation);

        return "/audit/details-operation";
    }

    @GetMapping("/lots/{lotId}")
    public String afficherHistoriqueLot(
            @PathVariable Long lotId,
            Model model){
        List<EvenementTracabilite> listeEvents =
                evenementTracabiliteService.trouverParLot(lotId);
        model.addAttribute("evenements" , listeEvents);


        return "/audit/historique-lot";
    }

}
