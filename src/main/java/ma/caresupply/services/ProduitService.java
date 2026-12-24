package ma.caresupply.services;


import lombok.RequiredArgsConstructor;
import ma.caresupply.model.produits.Produit;
import ma.caresupply.dto.ProduitForm;
import ma.caresupply.repository.ProduitRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class ProduitService {
    private final ProduitRepository produitRepo ;

    public Produit getById(Long id){
        return produitRepo.findById(id).
                orElseThrow(() -> new IllegalArgumentException("Produit introuvable"));
    }

    public List<Produit> getListeMedicaments(){
        return produitRepo.findAll() ;
    }
    public List<Produit> getListeMedicaments(String keyword){

        List<Produit> unique = Stream.concat(
                produitRepo.findByCodeContainingIgnoreCase(keyword).stream(),
                        produitRepo.findByDesignationContainingIgnoreCase(keyword).stream())
                .distinct()
                .toList();
        return unique ;
    }

    public Produit creer(ProduitForm form) {
        Produit produit = new Produit();
        appliquerFormulaire(produit, form);
        return produitRepo.save(produit);
    }

    public Produit modifier(Long id, ProduitForm form) {
        Produit produit = getById(id);
        appliquerFormulaire(produit, form);
        return produitRepo.save(produit);
    }

    private void appliquerFormulaire(Produit produit, ProduitForm form) {
        produit.setDesignation(form.getDesignation().trim());
        produit.setCode(form.getCode().trim());
        produit.setCategorie(form.getCategorie());
        produit.setConditionsConservation(form.getConditionsConservation());
        produit.setContraintesDistribution(form.getContraintesDistribution());
        produit.setSoumisReglesParticulieres(form.isSoumisReglesParticulieres());
        produit.setPrix(form.getPrix().setScale(2, RoundingMode.HALF_UP));
    }
}
