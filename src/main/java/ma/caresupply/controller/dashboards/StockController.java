package ma.caresupply.controller.dashboards;

import ma.caresupply.dto.CorrectionStockForm;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.enums.Role;
import ma.caresupply.model.stock.Stock;
import ma.caresupply.services.MouvementStockService;
import ma.caresupply.services.StockService;
import ma.caresupply.services.UtilisateurService;
import ma.caresupply.services.dashboards.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class StockController {
    private final DashboardService dashboards;
    private final UtilisateurService utilisateurs;
    private final StockService stockService;
    private final MouvementStockService mouvementStockService;

    public StockController(DashboardService dashboards,
                           UtilisateurService utilisateurs,
                           StockService stockService,
                           MouvementStockService mouvementStockService) {
        this.dashboards = dashboards;
        this.utilisateurs = utilisateurs;
        this.stockService = stockService;
        this.mouvementStockService = mouvementStockService;
    }

    @GetMapping("/depot/tableau-de-bord")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String tableauDeBord(Authentication authentication, Model model) {
        var user = utilisateurs.trouverParEmail(authentication.getName());
        if (user.getEtablissement() == null) {
            throw new IllegalStateException("Aucun dépôt n'est associé à cet utilisateur.");
        }
        model.addAttribute("dashboard", dashboards.depot(user.getEtablissement().getId()));
        model.addAttribute("pageTitle", "Tableau de bord");
        return "depot/tableau-de-bord";
    }

    @GetMapping("/stocks")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_DEPOT', 'ACHETEUR')")
    public String listerStocks(Authentication authentication, Model model) {
        Utilisateur user = utilisateurs.trouverParEmail(authentication.getName());
        List<Stock> stocks;
        if (user.getRole() == Role.GESTIONNAIRE_DEPOT && user.getEtablissement() != null) {
            stocks = stockService.trouverParDepot(user.getEtablissement().getId());
        } else {
            stocks = stockService.trouverTous();
        }
        model.addAttribute("stocks", stocks);
        model.addAttribute("pageTitle", "Stocks");
        return "stocks/liste";
    }

    @GetMapping("/stocks/correction")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String formulaireCorrection(@RequestParam(required = false) Long stockId,
                                       Authentication authentication,
                                       Model model) {
        Utilisateur user = utilisateurs.trouverParEmail(authentication.getName());
        List<Stock> stocks = user.getEtablissement() != null
                ? stockService.trouverParDepot(user.getEtablissement().getId())
                : stockService.trouverTous();
        CorrectionStockForm form = new CorrectionStockForm();
        if (stockId != null) {
            form.setStockId(stockId);
            stocks.stream()
                    .filter(s -> s.getId().equals(stockId))
                    .findFirst()
                    .ifPresent(s -> form.setNouvelleQuantite(s.getQuantitePhysique()));
        }
        model.addAttribute("correctionForm", form);
        model.addAttribute("stocks", stocks);
        model.addAttribute("pageTitle", "Correction de stock");
        return "stocks/correction";
    }

    @PostMapping("/stocks/correction")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String enregistrerCorrection(@ModelAttribute("correctionForm") CorrectionStockForm form,
                                        Authentication authentication,
                                        RedirectAttributes redirectAttributes) {
        try {
            Utilisateur user = utilisateurs.trouverParEmail(authentication.getName());
            stockService.corrigerStock(form, user);
            redirectAttributes.addFlashAttribute("successMessage", "Correction de stock enregistrée avec succès.");
            return "redirect:/stocks";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/stocks/correction" + (form.getStockId() != null ? "?stockId=" + form.getStockId() : "");
        }
    }

    @GetMapping("/mouvements-stock")
    @PreAuthorize("hasRole('GESTIONNAIRE_DEPOT')")
    public String listerMouvements(Authentication authentication, Model model) {
        Utilisateur user = utilisateurs.trouverParEmail(authentication.getName());
        var mouvements = user.getEtablissement() != null
                ? mouvementStockService.trouverParDepot(user.getEtablissement().getId())
                : mouvementStockService.trouverTous();
        model.addAttribute("mouvements", mouvements);
        model.addAttribute("pageTitle", "Mouvements de stock");
        return "stocks/mouvements";
    }
}
