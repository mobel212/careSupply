package ma.caresupply.config.web;

import ma.caresupply.model.produits.Produit;
import ma.caresupply.repository.ProduitRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class ProduitIdConverter implements Converter<String, Produit> {
    private final ProduitRepository produitRepository;

    public ProduitIdConverter(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public Produit convert(String source) {
        if (source == null || source.isBlank()) return null;
        try {
            return produitRepository.findById(Long.valueOf(source)).orElseThrow();
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Produit invalide", exception);
        }
    }
}
