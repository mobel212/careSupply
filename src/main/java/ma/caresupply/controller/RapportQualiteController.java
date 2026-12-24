package ma.caresupply.controller;

import lombok.RequiredArgsConstructor;
import ma.caresupply.services.mongo.RapportQualiteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/qualite/rapports")
@RequiredArgsConstructor
public class RapportQualiteController {

    private final RapportQualiteService rapportQualiteService;

    @GetMapping
    public String afficherRapports(Model model) {

        model.addAttribute(
                "rapports",
                rapportQualiteService.trouverTous()
        );

        return "qualite/rapports";
    }

    @GetMapping("/{id}")
    public String afficherRapport(
            @PathVariable String id,
            Model model) {

        model.addAttribute(
                "rapport",
                rapportQualiteService.trouverParId(id)
        );

        return "qualite/details-rapport";
    }

    @GetMapping("/lot/{lotId}")
    public String afficherRapportsLot(
            @PathVariable Long lotId,
            Model model) {

        model.addAttribute(
                "rapports",
                rapportQualiteService.trouverParLot(lotId)
        );

        model.addAttribute("lotId", lotId);

        return "qualite/rapports";
    }
}
