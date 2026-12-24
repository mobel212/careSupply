package ma.caresupply.services.mongo;


import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.mongo.RapportQualite;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.produits.Produit;
import ma.caresupply.model.qualite.ControleQualite;
import ma.caresupply.repository.mongo.RapportQualiteRepository;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RapportQualiteService {

    private final RapportQualiteRepository rapportQualiteRepository;

    public RapportQualite enregistrer(ControleQualite controle) {

        if (controle == null || controle.getLot() == null) {
            throw new IllegalArgumentException(
                    "Le contrôle et son lot sont obligatoires."
            );
        }

        Lot lot = controle.getLot();
        Produit produit = lot.getProduit();
        Utilisateur utilisateur = controle.getControleur();

        RapportQualite rapport = RapportQualite.builder()
                .controleId(controle.getId())

                .lotId(lot.getId())
                .numeroLot(lot.getNumeroLot())

                .produitId(produit != null ? produit.getId() : null)
                .codeProduit(produit != null ? produit.getCode() : null)
                .designationProduit(
                        produit != null ? produit.getDesignation() : null
                )

                .utilisateurId(utilisateur != null ? utilisateur.getId() : null)
                .nomUtilisateur(utilisateur != null ? utilisateur.getNom() : null)

                .dateControle(
                        controle.getDateControle() != null
                                ? controle.getDateControle()
                                .atZone(ZoneId.systemDefault())
                                .toInstant()
                                : java.time.Instant.now()
                )

                .typeControle("CONTROLE_QUALITE")
                .resultat(controle.getResultat())
                .observations(controle.getObservations())

                .criteresControle(new ArrayList<>())

                .referenceOperation("CTRL-" + controle.getId())

                .build();

        return rapportQualiteRepository.save(rapport);
    }

    public List<RapportQualite> trouverTous() {
        return rapportQualiteRepository.findAll();
    }

    public RapportQualite trouverParId(String id) {
        return rapportQualiteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rapport qualité introuvable.")
                );
    }

    public List<RapportQualite> trouverParLot(Long lotId) {
        return rapportQualiteRepository
                .findByLotIdOrderByDateControleDesc(lotId);
    }

    public List<RapportQualite> trouverParUtilisateur(Long utilisateurId) {
        return rapportQualiteRepository
                .findByUtilisateurIdOrderByDateControleDesc(utilisateurId);
    }
}
