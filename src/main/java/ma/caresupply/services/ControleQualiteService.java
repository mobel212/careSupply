package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.qualite.ControleQualite;
import ma.caresupply.repository.ControleQualiteRepository;
import ma.caresupply.repository.LotRepository;
import ma.caresupply.services.mongo.RapportQualiteService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ControleQualiteService {

    private final ControleQualiteRepository controleQualiteRepository;
    private final LotRepository lotRepository;
    private final RapportQualiteService rapportQualiteService;

    @org.springframework.transaction.annotation.Transactional
    public ControleQualite ajouterControle(
            ControleQualite controle,
            Long lotId) {

        Lot lot = lotRepository.findById(lotId)
                .orElseThrow(() ->
                        new RuntimeException("Lot introuvable"));

        controle.setLot(lot);
        if (controle.getDateControle() == null) {
            controle.setDateControle(java.time.LocalDateTime.now());
        }

        // Enregistrement officiel dans la base relationnelle
        ControleQualite controleSauve =
                controleQualiteRepository.save(controle);

        // Création automatique du rapport dans MongoDB
        rapportQualiteService.enregistrer(controleSauve);

        return controleSauve;
    }
}