package ma.caresupply.controller;

import ma.caresupply.model.produits.Produit;
import ma.caresupply.dto.ProduitForm;
import ma.caresupply.services.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import java.math.BigDecimal;


@Controller
@RequestMapping({"/medicaments", "/produits"})
public class ProduitController {
    private final ProduitService produitService ;

    @Autowired
    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping
    public String afficherProduits(@RequestParam(name="keyword" , required = false) String keyword ,Model model){

        if(keyword == null || keyword.isBlank()) {
            model.addAttribute("listeMedicaments", produitService.getListeMedicaments());
        }else {
            model.addAttribute("keyword" , keyword);
            model.addAttribute("listeMedicaments" ,produitService.getListeMedicaments(keyword));
        }
        model.addAttribute("pageTitle", "Catalogue des produits");
        return "medicaments";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("produitForm", new ProduitForm());
        model.addAttribute("pageTitle", "Nouveau produit");
        return "produit/formulaire";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @org.springframework.web.bind.annotation.ModelAttribute("produitForm") ProduitForm form,
                          BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Nouveau produit");
            return "produit/formulaire";
        }
        produitService.creer(form);
        return "redirect:/medicaments";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        Produit produit = produitService.getById(id);
        ProduitForm form = new ProduitForm();
        form.setDesignation(produit.getDesignation()); form.setCode(produit.getCode());
        form.setCategorie(produit.getCategorie()); form.setConditionsConservation(produit.getConditionsConservation());
        form.setContraintesDistribution(produit.getContraintesDistribution());
        form.setSoumisReglesParticulieres(produit.isSoumisReglesParticulieres()); form.setPrix(produit.getPrix());
        model.addAttribute("produitId", id); model.addAttribute("produitForm", form);
        model.addAttribute("pageTitle", "Modifier le produit");
        return "produit/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String enregistrerModification(@PathVariable Long id,
            @Valid @org.springframework.web.bind.annotation.ModelAttribute("produitForm") ProduitForm form,
            BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("produitId", id); model.addAttribute("pageTitle", "Modifier le produit");
            return "produit/formulaire";
        }
        produitService.modifier(id, form);
        return "redirect:/medicaments/" + id;
    }

    @GetMapping("/{id}/prix")
    @org.springframework.web.bind.annotation.ResponseBody
    public PrixProduit afficherPrix(@PathVariable Long id) {
        Produit produit = produitService.getById(id);
        return new PrixProduit(produit.getId(), produit.getPrix());
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("produit", produitService.getById(id));
        model.addAttribute("pageTitle", "Détail du produit");
        return "produit/details";
    }

    public record PrixProduit(Long id, BigDecimal prix) { }

}
