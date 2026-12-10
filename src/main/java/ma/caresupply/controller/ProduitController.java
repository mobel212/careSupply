package ma.caresupply.controller;

import ma.caresupply.model.produits.Produit;
import ma.caresupply.services.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/medicaments")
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
        return "medicaments";
    }

}
