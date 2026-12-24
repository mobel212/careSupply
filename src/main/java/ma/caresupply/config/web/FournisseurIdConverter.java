package ma.caresupply.config.web;

import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.repository.FournisseurRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class FournisseurIdConverter implements Converter<String, Fournisseur> {
    private final FournisseurRepository fournisseurRepository;

    public FournisseurIdConverter(FournisseurRepository fournisseurRepository) {
        this.fournisseurRepository = fournisseurRepository;
    }

    @Override
    public Fournisseur convert(String source) {
        if (source == null || source.isBlank()) return null;
        try {
            return fournisseurRepository.findById(Long.valueOf(source)).orElseThrow();
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Fournisseur invalide", exception);
        }
    }
}
