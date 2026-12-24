package ma.caresupply.config.web;

import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.repository.DepotRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class DepotIdConverter implements Converter<String, Depot> {
    private final DepotRepository depotRepository;

    public DepotIdConverter(DepotRepository depotRepository) {
        this.depotRepository = depotRepository;
    }

    @Override
    public Depot convert(String source) {
        if (source == null || source.isBlank()) return null;
        try {
            return depotRepository.findById(Long.valueOf(source)).orElseThrow();
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Dépôt invalide", exception);
        }
    }
}
