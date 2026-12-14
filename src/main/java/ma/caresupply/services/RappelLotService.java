package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.enums.StatutLot;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.qualite.RappelLot;
import ma.caresupply.repository.LotRepository;
import ma.caresupply.repository.RappelLotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RappelLotService {

    private final LotRepository lotRepository;
    private final RappelLotRepository rappelLotRepository;

    // transactional permet de annuler les modifications de statut si l'ajout makmelch
    @Transactional
    public RappelLot ajouterRappel(RappelLot rappelLot, Long idLot) {

        // 1. Récupérer le lot
        Lot lot = lotRepository.findById(idLot)
                .orElseThrow(() -> new RuntimeException("Lot introuvable"));

        // 2. Associer le lot au rappel
        rappelLot.setLot(lot);

        // 3. Bloquer automatiquement le lot
        lot.setStatut(StatutLot.BLOQUE);

        // 4. Enregistrer le rappel
        return rappelLotRepository.save(rappelLot);
    }

    public List<RappelLot>  getAllRappels() {return rappelLotRepository.findAll();}
}