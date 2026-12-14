package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.qualite.ControleQualite;
import ma.caresupply.repository.ControleQualiteRepository;
import ma.caresupply.repository.LotRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ControleQualiteService {
    private ControleQualiteRepository controleQualiteRepository ;
    private LotRepository lotRepository;

    public ControleQualite ajouterControle(ControleQualite controle, Long lotId) {
        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new RuntimeException("Lot introuvable"));
        controle.setLot(lot);
        return controleQualiteRepository.save(controle);
    }
}
