package ma.caresupply.services;

import lombok.RequiredArgsConstructor;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.approvisionnement.LigneCommande;
import ma.caresupply.model.approvisionnement.LigneReception;
import ma.caresupply.model.approvisionnement.Reception;
import ma.caresupply.model.enums.StatutCommande;
import ma.caresupply.model.enums.StatutLot;
import ma.caresupply.model.enums.StatutReception;
import ma.caresupply.model.enums.TypeMouvement;
import ma.caresupply.model.mongo.EvenementTracabilite;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.stock.MouvementStock;
import ma.caresupply.model.stock.Stock;
import ma.caresupply.repository.LotRepository;
import ma.caresupply.repository.MouvementStockRepository;
import ma.caresupply.repository.ReceptionRepository;
import ma.caresupply.repository.StockRepository;
import ma.caresupply.services.mongo.EvenementTracabiliteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReceptionService {
    private final ReceptionRepository receptionRepository;
    private final LigneCommandeService ligneCommandeService;
    private final EvenementTracabiliteService evenementTracabiliteService;
    private final CommandeService commandeService;
    private final LotRepository lotRepository;
    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final AlerteService alerteService;

    public List<Reception> afficherReceptionsParCommande(Long idCommande) {
        return receptionRepository.findAllByCommande_id(idCommande);
    }

    public List<Reception> afficherAllReceptions() {
        return receptionRepository.findAll();
    }

    @Transactional
    public Reception ajouterReception(Reception reception) {
        if (reception.getCommande() == null || reception.getCommande().getId() == null) {
            throw new IllegalArgumentException("La commande est obligatoire pour enregistrer une réception.");
        }
        Commande commande = commandeService.getById(reception.getCommande().getId());
        reception.setCommande(commande);

        if (reception.getDateReception() == null) {
            reception.setDateReception(LocalDateTime.now());
        }
        if (reception.getNumeroBonReception() == null || reception.getNumeroBonReception().isBlank()) {
            reception.setNumeroBonReception("BR-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                    + "-" + System.currentTimeMillis() % 10000);
        }

        int totalRecue = 0;
        for (LigneReception ligneReception : reception.getLignes()) {
            if (ligneReception.getLigneCommande() == null || ligneReception.getLigneCommande().getId() == null) {
                throw new IllegalArgumentException("Une ligne de commande est obligatoire pour chaque ligne reçue.");
            }
            LigneCommande lc = ligneCommandeService.getById(ligneReception.getLigneCommande().getId());
            if (lc.getCommande() == null || !commande.getId().equals(lc.getCommande().getId())) {
                throw new IllegalArgumentException("La ligne de commande ne correspond pas à la commande sélectionnée.");
            }
            ligneReception.setLigneCommande(lc);
            ligneReception.setReception(reception);

            int qteRecue = ligneReception.getQuantiteRecue();
            totalRecue += qteRecue;
            ligneCommandeService.incrementerQteRecueLigneCommande(qteRecue, lc.getId());

            if (ligneReception.getLots() != null) {
                List<Lot> lotsValides = new ArrayList<>();
                for (Lot lot : ligneReception.getLots()) {
                    if (lot.getNumeroLot() != null && !lot.getNumeroLot().isBlank()) {
                        lot.setProduit(lc.getProduit());
                        lot.setLigneReception(ligneReception);
                        if (lot.getStatut() == null) {
                            lot.setStatut(StatutLot.EN_CONTROLE);
                        }
                        lotsValides.add(lot);
                    }
                }
                ligneReception.setLots(lotsValides);
            }
        }

        int totalCommandee = commande.getLignes().stream()
                .mapToInt(LigneCommande::getQuantiteCommandee)
                .sum();
        int totalDejaRecue = commande.getLignes().stream()
                .mapToInt(LigneCommande::getQuantiteRecue)
                .sum();

        if (totalRecue == 0) {
            reception.setStatut(StatutReception.EN_ATTENTE);
        } else if (totalDejaRecue + totalRecue >= totalCommandee) {
            reception.setStatut(StatutReception.COMPLETE);
        } else {
            reception.setStatut(StatutReception.PARTIELLE);
        }

        Reception saved = receptionRepository.save(reception);

        // Save lots & traceability events after persistence
        for (LigneReception ligneReception : saved.getLignes()) {
            LigneCommande lc = ligneReception.getLigneCommande();
            if (ligneReception.getLots() != null && !ligneReception.getLots().isEmpty()) {
                for (Lot lot : ligneReception.getLots()) {
                    lot.setLigneReception(ligneReception);
                    lot.setProduit(lc.getProduit());
                    if (lot.getStatut() == null) {
                        lot.setStatut(StatutLot.EN_CONTROLE);
                    }
                    lotRepository.save(lot);
                }
            }

            EvenementTracabilite event = new EvenementTracabilite();
            event.setSourceId(commande.getFournisseur() != null ? commande.getFournisseur().getId() : null);
            event.setDestinationId(commande.getDepot() != null ? commande.getDepot().getId() : null);
            event.setUtilisateurId(commande.getAcheteur() != null ? commande.getAcheteur().getId() : null);
            event.setProduitId(lc.getProduit() != null ? lc.getProduit().getId() : null);
            event.setQuantite(ligneReception.getQuantiteRecue());
            event.setReferenceOperation(saved.getNumeroBonReception());

            Map<String, Object> details = new HashMap<>();
            details.put("commandeId", commande.getId());
            if (event.getSourceId() != null) {
                details.put("fournisseurId", event.getSourceId());
                details.put("fournisseurNom", commande.getFournisseur().getNom());
            }
            details.put("quantiteRecue", ligneReception.getQuantiteRecue());
            details.put("quantiteAcceptee", ligneReception.getQuantiteAcceptee());
            details.put("quantiteRejetee", ligneReception.getQuantiteRejetee());
            details.put("quantiteCommandee", lc.getQuantiteCommandee());
            details.put("statutReception", saved.getStatut() != null ? saved.getStatut().name() : null);
            event.setDetails(details);

            evenementTracabiliteService.enregistrerReception(event);
        }

        StatutCommande nouveauStatut = (totalDejaRecue + totalRecue >= totalCommandee)
                ? StatutCommande.LIVREE
                : StatutCommande.PARTIELLEMENT_LIVREE;
        commandeService.changerStatutCommande(commande.getId(), nouveauStatut);

        return saved;
    }

    @Transactional
    public Reception validerReception(Long receptionId, Utilisateur responsable) {
        Reception reception = afficherReception(receptionId);
        if (reception.getStatut() == StatutReception.REFUSEE) {
            throw new IllegalStateException("Une réception refusée ne peut pas être validée.");
        }
        Commande commande = reception.getCommande();
        if (commande == null || commande.getDepot() == null) {
            throw new IllegalStateException("La réception n'est associée à aucun dépôt.");
        }

        for (LigneReception ligne : reception.getLignes()) {
            int acceptee = ligne.getQuantiteAcceptee();
            if (acceptee <= 0 || ligne.getLigneCommande() == null) {
                continue;
            }
            Lot lot = (ligne.getLots() != null && !ligne.getLots().isEmpty())
                    ? ligne.getLots().get(0)
                    : null;
            if (lot == null) {
                lot = new Lot();
                lot.setNumeroLot("LOT-REC-" + reception.getId() + "-" + ligne.getId());
                lot.setProduit(ligne.getLigneCommande().getProduit());
                lot.setLigneReception(ligne);
                lot.setDateFabrication(LocalDate.now());
                lot.setStatut(StatutLot.EN_CONTROLE);
                lot = lotRepository.save(lot);
            }

            final Lot lotPourStock = lot;

            Stock stock = stockRepository.findByDepot_IdAndLot_Id(
                    commande.getDepot().getId(),
                    lotPourStock.getId()
            ).orElseGet(() -> {
                Stock s = new Stock();
                s.setDepot(commande.getDepot());
                s.setLot(lotPourStock);
                s.setQuantitePhysique(0);
                s.setQuantiteReservee(0);
                s.setSeuilMinimum(10);
                s.setEmplacement("Zone réception");
                return s;
            });
            stock.setQuantitePhysique(stock.getQuantitePhysique() + acceptee);
            stock = stockRepository.save(stock);

            MouvementStock mvt = new MouvementStock();
            mvt.setDateMouvement(LocalDateTime.now());
            mvt.setType(TypeMouvement.ENTREE);
            mvt.setQuantite(acceptee);
            mvt.setMotif("Validation physique réception #" + reception.getId());
            mvt.setReferenceOperation(reception.getNumeroBonReception());
            mvt.setStock(stock);
            mvt.setUtilisateur(responsable);
            mouvementStockRepository.save(mvt);

            Map<String, Object> details = new HashMap<>();
            details.put("receptionId", reception.getId());
            details.put("numeroBonReception", reception.getNumeroBonReception());
            details.put("quantiteAcceptee", acceptee);
            details.put("quantiteRejetee", ligne.getQuantiteRejetee());

            EvenementTracabilite evt = EvenementTracabilite.builder()
                    .typeEvenement("RECEPTION_VALIDEE")
                    .lotId(lot.getId())
                    .numeroLot(lot.getNumeroLot())
                    .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                    .quantite(acceptee)
                    .sourceId(commande.getFournisseur() != null ? commande.getFournisseur().getId() : null)
                    .destinationId(commande.getDepot().getId())
                    .utilisateurId(responsable != null ? responsable.getId() : null)
                    .referenceOperation(reception.getNumeroBonReception())
                    .details(details)
                    .build();
            evenementTracabiliteService.enregistrer(evt);

            alerteService.verifierEtMettreAJourAlerte(stock);
        }

        reception.setStatut(StatutReception.COMPLETE);
        Reception saved = receptionRepository.save(reception);

        boolean commandeComplete = commande.getLignes().stream()
                .allMatch(l -> l.getQuantiteRecue() >= l.getQuantiteCommandee());
        commandeService.changerStatutCommande(
                commande.getId(),
                commandeComplete ? StatutCommande.LIVREE : StatutCommande.PARTIELLEMENT_LIVREE
        );
        return saved;
    }

    public List<Reception> afficherReceptionsParStatut(StatutReception statutReception) {
        return receptionRepository.findAllByStatut(statutReception);
    }

    public Reception afficherReception(Long receptionId) {
        return receptionRepository.findById(receptionId)
                .orElseThrow(() -> new RuntimeException("Réception introuvable : " + receptionId));
    }

    @Transactional
    public void enregistreLignesReception(Reception reception, BindingResult result) {
        if (reception.getCommande() == null || reception.getCommande().getId() == null) {
            result.reject("reception.commande.requise", "Veuillez sélectionner une commande.");
        }
        if (reception.getLignes() != null) {
            reception.getLignes().forEach(l -> l.setReception(reception));
        }

        if (reception.getLignes() == null || reception.getLignes().isEmpty()) {
            result.reject("reception.lignes.vide",
                    "La réception doit contenir au moins une ligne pour être enregistrée.");
        } else {
            for (int i = 0; i < reception.getLignes().size(); i++) {
                LigneReception ligneReception = reception.getLignes().get(i);
                if (ligneReception.getLigneCommande() == null || ligneReception.getLigneCommande().getId() == null) {
                    result.rejectValue("lignes[" + i + "].ligneCommande",
                            "reception.ligneCommande.requis",
                            "La ligne de commande est obligatoire.");
                } else {
                    int qteRecue = ligneReception.getQuantiteRecue();
                    int qteAcceptee = ligneReception.getQuantiteAcceptee();
                    int qteRejetee = ligneReception.getQuantiteRejetee();

                    if (qteRecue < 0 || qteAcceptee < 0 || qteRejetee < 0) {
                        result.rejectValue(
                                "lignes[" + i + "].quantiteRecue",
                                "reception.quantite.negative",
                                "Les quantités ne peuvent pas être négatives."
                        );
                    }

                    int qteRestante = ligneCommandeService.getQuantiteRestante(ligneReception.getLigneCommande().getId());
                    if (qteRecue > qteRestante) {
                        result.rejectValue(
                                "lignes[" + i + "].quantiteRecue",
                                "reception.ligneCommande.quantiteRecue",
                                "La quantité reçue (" + qteRecue + ") dépasse la quantité restante (" + qteRestante + ")."
                        );
                    }

                    if ((qteAcceptee + qteRejetee) > qteRecue) {
                        result.rejectValue(
                                "lignes[" + i + "].quantiteAcceptee",
                                "reception.ligneCommande.quantiteAccepteeEtRejetee",
                                "La somme des quantités acceptée et rejetée ne peut pas dépasser la quantité reçue."
                        );
                    }
                }
            }
        }
    }
}
