package ma.caresupply.controller.dashboards;

import ma.caresupply.services.*;
import ma.caresupply.services.dashboards.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@PreAuthorize("hasRole('AUDITEUR')")
public class AuditController {
    private final DashboardService dashboards;
    private final UtilisateurService utilisateurService;
    private final CommandeService commandeService;
    private final ReceptionService receptionService;
    private final TransfertService transfertService;
    private final StockService stockService;
    private final MouvementStockService mouvementStockService;

    public AuditController(DashboardService dashboards,
                           UtilisateurService utilisateurService,
                           CommandeService commandeService,
                           ReceptionService receptionService,
                           TransfertService transfertService,
                           StockService stockService,
                           MouvementStockService mouvementStockService) {
        this.dashboards = dashboards;
        this.utilisateurService = utilisateurService;
        this.commandeService = commandeService;
        this.receptionService = receptionService;
        this.transfertService = transfertService;
        this.stockService = stockService;
        this.mouvementStockService = mouvementStockService;
    }

    @GetMapping("/audit/tableau-de-bord")
    public String tableauDeBord(Model model) {
        model.addAttribute("dashboard", dashboards.auditeur());
        model.addAttribute("pageTitle", "Tableau de bord");
        return "audit/tableau-de-bord";
    }

    @GetMapping("/audit/utilisateurs")
    public String utilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.trouverTous());
        model.addAttribute("pageTitle", "Audit — Utilisateurs");
        return "audit/utilisateurs";
    }

    @GetMapping("/audit/commandes")
    public String commandes(Model model) {
        model.addAttribute("commandes", commandeService.getListeCommandes());
        model.addAttribute("pageTitle", "Audit — Commandes");
        return "audit/commandes";
    }

    @GetMapping("/audit/receptions")
    public String receptions(Model model) {
        model.addAttribute("receptions", receptionService.afficherAllReceptions());
        model.addAttribute("pageTitle", "Audit — Réceptions");
        return "audit/receptions";
    }

    @GetMapping("/audit/transferts")
    public String transferts(Model model) {
        model.addAttribute("transferts", transfertService.trouverTous());
        model.addAttribute("pageTitle", "Audit — Transferts");
        return "audit/transferts";
    }

    @GetMapping("/audit/stocks")
    public String stocks(Model model) {
        model.addAttribute("stocks", stockService.trouverTous());
        model.addAttribute("pageTitle", "Audit — Stocks");
        return "audit/stocks";
    }

    @GetMapping("/audit/mouvements")
    public String mouvements(Model model) {
        model.addAttribute("mouvements", mouvementStockService.trouverTous());
        model.addAttribute("pageTitle", "Audit — Mouvements de stock");
        return "audit/mouvements";
    }
}
