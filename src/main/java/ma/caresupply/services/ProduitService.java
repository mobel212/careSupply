package ma.caresupply.services;


import lombok.RequiredArgsConstructor;
import ma.caresupply.model.produits.Produit;
import ma.caresupply.repository.ProduitRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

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
}
