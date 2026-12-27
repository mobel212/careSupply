package ma.caresupply.controller.mongo;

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

import java.util.Collections;
import java.util.List;

@RequestMapping("/audit/operations")
@Controller
public class EvenementTracabiliteController {
    private final UtilisateurService utilisateurService;
    private final EvenementTracabiliteService evenementTracabiliteService;

    public EvenementTracabiliteController(UtilisateurService utilisateurService,
                                          EvenementTracabiliteService evenementTracabiliteService) {
        this.utilisateurService = utilisateurService;
        this.evenementTracabiliteService = evenementTracabiliteService;
    }

    @GetMapping
    public String afficherOperations(Model model, Authentication authentication) {
        Utilisateur user = utilisateurService.trouverParEmail(authentication.getName());
        if (user.getEtablissement() != null) {
            Long etabId = user.getEtablissement().getId();
            model.addAttribute("operationsParSource", evenementTracabiliteService.trouverTousPourSource(etabId));
            model.addAttribute("operationsParDest", evenementTracabiliteService.trouverTousPourDestination(etabId));
            model.addAttribute("toutesOperations", Collections.emptyList());
            model.addAttribute("modeGlobal", false);
        } else {
            List<EvenementTracabilite> tous = evenementTracabiliteService.trouverTous();
            model.addAttribute("toutesOperations", tous);
            model.addAttribute("operationsParSource", Collections.emptyList());
            model.addAttribute("operationsParDest", Collections.emptyList());
            model.addAttribute("modeGlobal", true);
        }
        model.addAttribute("pageTitle", "Opérations de traçabilité");
        return "audit/operations";
    }

    @GetMapping("/{referenceOperation}")
    public String afficherDetailsOperation(@PathVariable String referenceOperation, Model model) {
        List<EvenementTracabilite> listeEvents = evenementTracabiliteService.trouverParOperation(referenceOperation);
        model.addAttribute("evenements", listeEvents);
        model.addAttribute("referenceOperation", referenceOperation);
        model.addAttribute("pageTitle", "Opération " + referenceOperation);
        return "audit/details-operation";
    }

    @GetMapping("/lots/{lotId}")
    public String afficherHistoriqueLot(@PathVariable Long lotId, Model model) {
        List<EvenementTracabilite> listeEvents = evenementTracabiliteService.trouverParLot(lotId);
        model.addAttribute("evenements", listeEvents);
        model.addAttribute("lotId", lotId);
        model.addAttribute("pageTitle", "Historique du lot #" + lotId);
        return "audit/historique-lot";
    }
}
