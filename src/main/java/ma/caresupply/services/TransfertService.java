package ma.caresupply.services;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import ma.caresupply.dto.transfert.DetailLotTransfertDTO;
import ma.caresupply.dto.transfert.LigneTransfertDTO;
import ma.caresupply.dto.transfert.ReceptionTransfertDTO;
import ma.caresupply.dto.transfert.TransfertDTO;
import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.model.acteurs.Utilisateur;
import ma.caresupply.model.enums.StatutLot;
import ma.caresupply.model.enums.StatutTransfert;
import ma.caresupply.model.enums.TypeMouvement;
import ma.caresupply.model.mongo.EvenementTracabilite;
import ma.caresupply.model.produits.Lot;
import ma.caresupply.model.produits.Produit;
import ma.caresupply.model.stock.MouvementStock;
import ma.caresupply.model.stock.Stock;
import ma.caresupply.model.transfert.DetailLotTransfert;
import ma.caresupply.model.transfert.LigneTransfert;
import ma.caresupply.model.transfert.Transfert;
import ma.caresupply.repository.*;
import ma.caresupply.services.mongo.EvenementTracabiliteService;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

@Service
@RequiredArgsConstructor
public class TransfertService {

    private final TransfertRepository transfertRepository;
    private final DepotRepository depotRepository;
    private final ProduitService produitService;
    private final LotRepository lotRepository;
    private final StockRepository stockRepository;
    private final DetailLotTransfertRepository detailLotTransfertRepository;
    private final MouvementStockRepository mouvementStockRepository;
    private final ProduitRepository produitRepository ;
    private final EvenementTracabiliteService evenementTracabiliteService;

    // ==========================================
    // 1. CREATION D'UNE DEMANDE PAR LE PHARMACIEN
    // ==========================================

    @Transactional
    public void creerDemande(TransfertDTO transfertDTO, Utilisateur user) {

        if (user.getEtablissement() == null) {
            throw new IllegalArgumentException(
                    "Aucune pharmacie n'est associée à cet utilisateur.");
        }

        Depot depotOrigine = depotRepository.findById(
                transfertDTO.getDepotOrigineId()
        ).orElseThrow(() ->
                new IllegalArgumentException("Dépôt d'origine introuvable"));

        if (transfertDTO.getLignes() == null
                || transfertDTO.getLignes().isEmpty()) {
            throw new IllegalArgumentException("Aucun produit demandé.");
        }

        Transfert transfert = new Transfert();

        transfert.setDateDemande(LocalDateTime.now());
        transfert.setDemandeur(user);
        transfert.setOrigine(depotOrigine);
        transfert.setDestination(user.getEtablissement());
        transfert.setStatut(StatutTransfert.DEMANDE);

        List<LigneTransfert> lignes = new ArrayList<>();

        for (LigneTransfertDTO dto : transfertDTO.getLignes()) {

            if (dto.getQuantiteDemandee() <= 0) {
                throw new IllegalArgumentException(
                        "La quantité demandée doit être positive.");
            }

            Produit produit = produitService.getById(dto.getProduitId());

            LigneTransfert ligne = new LigneTransfert();
            ligne.setProduit(produit);
            ligne.setQuantiteDemandee(dto.getQuantiteDemandee());
            ligne.setTransfert(transfert);

            lignes.add(ligne);
        }

        transfert.setLignes(lignes);
        transfertRepository.save(transfert);
    }


    // ==========================================
    // 2. CONSULTATION DES TRANSFERTS
    // ==========================================

    // Transferts destinés à une pharmacie
    public List<Transfert> afficherTransfertsPharmacie(Long pharmacieId) {
        return transfertRepository.findAllByDestination_Id(pharmacieId);
    }

    // Demandes dont le dépôt est l'origine
    public List<Transfert> afficherDemandesDepot(Long depotId) {
        return transfertRepository.findAllByOrigine_Id(depotId);
    }

    // Tous les transferts (auditeur)
    public List<Transfert> trouverTous() {
        return transfertRepository.findAll();
    }

    // Consulter un transfert
    public Transfert afficherTransfert(Long id) {
        return transfertRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Demande de transfert introuvable."));
    }


    // ==========================================
    // 3. VALIDATION ET REFUS
    // ==========================================

    @Transactional
    public void validerTransfert(Long id) {

        Transfert transfert = afficherTransfert(id);

        if (transfert.getStatut() != StatutTransfert.DEMANDE) {
            throw new IllegalStateException(
                    "Cette demande ne peut pas être validée.");
        }

        transfert.setStatut(StatutTransfert.APPROUVE);
        transfertRepository.save(transfert);
    }

    @Transactional
    public void refuserTransfert(Long id) {

        Transfert transfert = afficherTransfert(id);

        if (transfert.getStatut() != StatutTransfert.DEMANDE) {
            throw new IllegalStateException(
                    "Cette demande ne peut pas être refusée.");
        }

        // Ton enum ne contient pas REFUSE.
        // Il faudra ajouter REFUSE à StatutTransfert.
        transfert.setStatut(StatutTransfert.REFUSE);

        transfertRepository.save(transfert);
    }


    // ==========================================
    // 4. ANNULATION
    // ==========================================

    @Transactional
    public boolean annulerTransfert(Long id) {

        Transfert transfert = afficherTransfert(id);

        if (transfert.getStatut() == StatutTransfert.DEMANDE
                || transfert.getStatut() == StatutTransfert.APPROUVE) {

            transfert.setStatut(StatutTransfert.ANNULE);
            transfertRepository.save(transfert);

            return true;
        }

        return false;
    }


    // ==========================================
    // 5. CHARGEMENT DES INFORMATIONS DES FORMULAIRES
    // ==========================================

    public void loadInfosForm(Model model) {

        List<Depot> depots = depotRepository.findAll();
        List<Produit> produits = produitService.getListeMedicaments();

        model.addAttribute("depots", depots);
        model.addAttribute("produits", produits);
    }

    // Lots ayant du stock disponible dans le dépôt du transfert
    public void loadInfosPreparation(Long transfertId, Model model) {

        Transfert transfert = afficherTransfert(transfertId);

        List<Stock> stocks = stockRepository.findByDepot_Id(
                transfert.getOrigine().getId());

        List<Stock> stocksDisponibles = stocks.stream()
                .filter(s -> s.getLot().getStatut() == StatutLot.DISPONIBLE)
                .filter(s -> s.getQuantitePhysique() - s.getQuantiteReservee() > 0)
                .filter(s -> s.getLot().getDatePeremption() == null
                        || !s.getLot().getDatePeremption().isBefore(LocalDate.now()))
                .toList();

        model.addAttribute("stocksDisponibles", stocksDisponibles);

        List<Produit> produitsDisponibles = stocksDisponibles.stream()
                .map(stock -> stock.getLot().getProduit())
                .distinct()
                .collect(Collectors.toList());

        model.addAttribute("produitsDisponibles", produitsDisponibles);
    }


    // ==========================================
    // 6. PREPARATION DES LOTS PAR LE GESTIONNAIRE
    // ==========================================

    @Transactional
    public void preparerTransfert(
            Long transfertId,
            List<DetailLotTransfertDTO> detailsDTO) {

        Transfert transfert = afficherTransfert(transfertId);

        if (transfert.getStatut() != StatutTransfert.APPROUVE) {
            throw new IllegalStateException(
                    "Le transfert doit être approuvé avant sa préparation.");
        }

        if (detailsDTO == null || detailsDTO.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucun lot n'a été sélectionné.");
        }

        // Une préparation ne doit pas être enregistrée deux fois.
        List<DetailLotTransfert> detailsExistants =
                detailLotTransfertRepository
                        .findByLigneTransfert_Transfert_Id(transfertId);

        if (!detailsExistants.isEmpty()) {
            throw new IllegalStateException(
                    "La préparation de ce transfert existe déjà.");
        }

        Map<Long, Integer> quantitesParProduit = new HashMap<>();

        List<DetailLotTransfert> details = new ArrayList<>();

        for (DetailLotTransfertDTO dto : detailsDTO) {

            if (dto.getQuantiteExpediee() <= 0) {
                throw new IllegalArgumentException(
                        "La quantité à expédier doit être positive.");
            }

            Lot lot = lotRepository.findById(dto.getLotId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Lot introuvable."));

            if (lot.getStatut() != StatutLot.DISPONIBLE) {
                throw new IllegalArgumentException(
                        "Le lot " + lot.getNumeroLot()
                                + " n'est pas disponible.");
            }

            if (lot.getDatePeremption() != null
                    && lot.getDatePeremption().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Le lot " + lot.getNumeroLot() + " est périmé.");
            }

            // Le lot doit appartenir au produit demandé.
            LigneTransfert ligne = transfert.getLignes().stream()
                    .filter(l -> l.getProduit().getId()
                            .equals(lot.getProduit().getId()))
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Ce lot ne correspond à aucun produit demandé."));



            // Vérifier que le lot appartient bien au dépôt d'origine.
            Stock stock = stockRepository.findByDepot_IdAndLot_Id(
                    transfert.getOrigine().getId(), lot.getId()
            ).orElseThrow(() ->
                    new IllegalArgumentException(
                            "Ce lot ne possède pas de stock dans le dépôt d'origine."));

            int disponible = stock.getQuantitePhysique()
                    - stock.getQuantiteReservee();

            if (dto.getQuantiteExpediee() > disponible) {
                throw new IllegalArgumentException(
                        "Stock insuffisant pour le lot "
                                + lot.getNumeroLot());
            }

            quantitesParProduit.merge(
                    ligne.getProduit().getId(),
                    dto.getQuantiteExpediee(),
                    Integer::sum
            );

            DetailLotTransfert detail = new DetailLotTransfert();
            detail.setLigneTransfert(ligne);
            detail.setLot(lot);
            detail.setQuantiteExpediee(dto.getQuantiteExpediee());
            detail.setQuantiteRecue(0);

            details.add(detail);
        }

        // Vérifier que la quantité préparée ne dépasse pas la demande.
        for (LigneTransfert ligne : transfert.getLignes()) {

            int quantitePreparee = quantitesParProduit.getOrDefault(
                    ligne.getProduit().getId(), 0);

            if (quantitePreparee > ligne.getQuantiteDemandee()) {
                throw new IllegalArgumentException(
                        "La quantité préparée dépasse la quantité demandée pour "
                                + ligne.getProduit().getDesignation());
            }
        }

        detailLotTransfertRepository.saveAll(details);

        transfert.setStatut(StatutTransfert.EN_PREPARATION);
        transfertRepository.save(transfert);
    }


    // ==========================================
    // 7. EXPEDITION DU TRANSFERT
    // ==========================================

    @Transactional
    public void expedierTransfert(Long transfertId) {
        expedierTransfert(transfertId, null);
    }

    @Transactional
    public void expedierTransfert(Long transfertId, Utilisateur responsable) {

        Transfert transfert = afficherTransfert(transfertId);

        if (transfert.getStatut() != StatutTransfert.EN_PREPARATION) {
            throw new IllegalStateException(
                    "Le transfert n'est pas prêt à être expédié.");
        }

        List<DetailLotTransfert> details =
                detailLotTransfertRepository
                        .findByLigneTransfert_Transfert_Id(transfertId);

        if (details.isEmpty()) {
            throw new IllegalStateException(
                    "Aucun lot n'a été préparé pour ce transfert.");
        }

        for (DetailLotTransfert detail : details) {

            Stock stock = stockRepository.findByDepot_IdAndLot_Id(
                    transfert.getOrigine().getId(),
                    detail.getLot().getId()
            ).orElseThrow(() ->
                    new IllegalArgumentException(
                            "Stock introuvable pour le lot "
                                    + detail.getLot().getNumeroLot()));

            int disponible = stock.getQuantitePhysique()
                    - stock.getQuantiteReservee();

            if (detail.getQuantiteExpediee() > disponible) {
                throw new IllegalStateException(
                        "Stock insuffisant au moment de l'expédition pour le lot "
                                + detail.getLot().getNumeroLot());
            }

            // Diminution du stock physique du dépôt.
            stock.setQuantitePhysique(
                    stock.getQuantitePhysique()
                            - detail.getQuantiteExpediee());

            stockRepository.save(stock);

            // Enregistrement du mouvement de stock.
            MouvementStock mouvement = new MouvementStock();

            mouvement.setDateMouvement(LocalDateTime.now());
            mouvement.setType(TypeMouvement.TRANSFERT);
            mouvement.setQuantite(detail.getQuantiteExpediee());
            mouvement.setMotif("Expédition d'un transfert interne");
            mouvement.setReferenceOperation("TRANSFERT-" + transfertId);
            mouvement.setStock(stock);
            mouvement.setUtilisateur(responsable);

            mouvementStockRepository.save(mouvement);
            Lot lot = detail.getLot();
            Map<String, Object> detailsEvt = new HashMap<>();
            detailsEvt.put("transfertId", transfertId);
            detailsEvt.put("statutTransfert", StatutTransfert.EXPEDIE.name());
            detailsEvt.put("motif", "Expédition d'un transfert interne");

            EvenementTracabilite evt = EvenementTracabilite.builder()
                    .lotId(lot.getId())
                    .numeroLot(lot.getNumeroLot())
                    .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                    .quantite(detail.getQuantiteExpediee())
                    .sourceId(transfert.getOrigine().getId())
                    .destinationId(transfert.getDestination() != null
                            ? transfert.getDestination().getId() : null)
                    .utilisateurId(responsable != null ? responsable.getId()
                            : (transfert.getDemandeur() != null ? transfert.getDemandeur().getId() : null))
                    .referenceOperation("TRANSFERT-" + transfertId)
                    .details(detailsEvt)
                    .build();

            evenementTracabiliteService.enregistrerExpedition(evt);
        }

        transfert.setDateExpedition(LocalDateTime.now());
        transfert.setStatut(StatutTransfert.EXPEDIE);

        transfertRepository.save(transfert);
    }


    // ==========================================
    // 8. CONFIRMATION DE RECEPTION PAR LE PHARMACIEN
    // ==========================================

    @Transactional
    public void confirmerReception(
            Long transfertId,
            List<ReceptionTransfertDTO> receptionDTO) {

        Transfert transfert = afficherTransfert(transfertId);

        if (transfert.getStatut() != StatutTransfert.EXPEDIE
                && transfert.getStatut()
                != StatutTransfert.RECU_PARTIELLEMENT) {

            throw new IllegalStateException(
                    "Ce transfert ne peut pas être réceptionné.");
        }

        if (receptionDTO == null || receptionDTO.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucune quantité reçue n'a été renseignée.");
        }

        List<DetailLotTransfert> details =
                detailLotTransfertRepository
                        .findByLigneTransfert_Transfert_Id(transfertId);

        if (receptionDTO.size() != details.size()) {
            throw new IllegalArgumentException(
                    "Vous devez renseigner la réception de chaque lot expédié.");
        }

        Set<Long> idsTraites = new HashSet<>();

        for (ReceptionTransfertDTO dto : receptionDTO) {

            if (!idsTraites.add(dto.getDetailLotTransfertId())) {
                throw new IllegalArgumentException(
                        "Un même lot ne peut pas être renseigné plusieurs fois.");
            }

            DetailLotTransfert detail = details.stream()
                    .filter(d -> d.getId().equals(dto.getDetailLotTransfertId()))
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Détail de lot introuvable pour ce transfert."));

            if (dto.getQuantiteRecue() < 0
                    || dto.getQuantiteRecue() > detail.getQuantiteExpediee()) {

                throw new IllegalArgumentException(
                        "La quantité reçue doit être comprise entre 0 et "
                                + detail.getQuantiteExpediee());
            }

            // La quantité indiquée représente le total reçu pour ce lot.
            detail.setQuantiteRecue(dto.getQuantiteRecue());
            detail.setObservation(dto.getObservation());

            detailLotTransfertRepository.save(detail);

            if (dto.getQuantiteRecue() > 0) {

                Lot lot = detail.getLot();
                Map<String, Object> detailsEvt = new HashMap<>();
                detailsEvt.put("transfertId", transfertId);
                if (transfert.getDemandeur() != null && transfert.getDemandeur().getEtablissement() != null) {
                    detailsEvt.put("etablissementDemandeur", transfert.getDemandeur().getEtablissement().getNom());
                } else if (transfert.getDestination() != null) {
                    detailsEvt.put("etablissementDemandeur", transfert.getDestination().getNom());
                }
                detailsEvt.put("quantiteExpediee", detail.getQuantiteExpediee());
                detailsEvt.put("quantiteRecue", dto.getQuantiteRecue());
                if (dto.getObservation() != null && !dto.getObservation().isBlank()) {
                    detailsEvt.put("observation", dto.getObservation());
                }

                EvenementTracabilite evt = EvenementTracabilite.builder()
                        .typeEvenement("TRANSFERT_RECEPTIONNE")
                        .lotId(lot.getId())
                        .numeroLot(lot.getNumeroLot())
                        .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                        .quantite(dto.getQuantiteRecue())
                        .sourceId(transfert.getOrigine().getId())
                        .destinationId(transfert.getDestination() != null
                                ? transfert.getDestination().getId() : null)
                        .utilisateurId(transfert.getDemandeur() != null ? transfert.getDemandeur().getId() : null)
                        .referenceOperation("TRANSFERT-" + transfertId)
                        .details(detailsEvt)
                        .build();

                evenementTracabiliteService.enregistrer(evt);
            }
        }

        boolean receptionComplete = details.stream()
                .allMatch(d ->
                        d.getQuantiteRecue() == d.getQuantiteExpediee());

        transfert.setDateReception(LocalDateTime.now());

        if (receptionComplete) {
            transfert.setStatut(StatutTransfert.RECU);
        } else {
            transfert.setStatut(StatutTransfert.RECU_PARTIELLEMENT);
        }

        transfertRepository.save(transfert);
    }

    @Transactional
    public void signalerEcart(Long transfertId, String motif, Long detailLotTransfertId, Utilisateur utilisateur) {
        Transfert transfert = afficherTransfert(transfertId);
        if (transfert.getStatut() != StatutTransfert.EXPEDIE
                && transfert.getStatut() != StatutTransfert.RECU_PARTIELLEMENT
                && transfert.getStatut() != StatutTransfert.RECU) {
            throw new IllegalStateException("Un écart ne peut être signalé que sur un transfert expédié ou reçu.");
        }
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Veuillez décrire l'écart constaté.");
        }

        List<DetailLotTransfert> details = detailLotTransfertRepository.findByLigneTransfert_Transfert_Id(transfertId);
        DetailLotTransfert cible = null;
        if (detailLotTransfertId != null) {
            cible = details.stream()
                    .filter(d -> d.getId().equals(detailLotTransfertId))
                    .findFirst()
                    .orElse(null);
        }
        if (cible == null && !details.isEmpty()) {
            cible = details.get(0);
        }
        if (cible != null) {
            String existante = cible.getObservation();
            String maj = (existante == null || existante.isBlank())
                    ? "ÉCART: " + motif.trim()
                    : existante + " | ÉCART: " + motif.trim();
            cible.setObservation(maj);
            detailLotTransfertRepository.save(cible);

            Lot lot = cible.getLot();
            Map<String, Object> detailsEvt = new HashMap<>();
            detailsEvt.put("transfertId", transfertId);
            detailsEvt.put("motifEcart", motif.trim());
            detailsEvt.put("quantiteExpediee", cible.getQuantiteExpediee());
            detailsEvt.put("quantiteRecue", cible.getQuantiteRecue());

            EvenementTracabilite evt = EvenementTracabilite.builder()
                    .typeEvenement("ECART_SIGNALE")
                    .lotId(lot.getId())
                    .numeroLot(lot.getNumeroLot())
                    .produitId(lot.getProduit() != null ? lot.getProduit().getId() : null)
                    .quantite(cible.getQuantiteExpediee() - cible.getQuantiteRecue())
                    .sourceId(transfert.getOrigine() != null ? transfert.getOrigine().getId() : null)
                    .destinationId(transfert.getDestination() != null ? transfert.getDestination().getId() : null)
                    .utilisateurId(utilisateur != null ? utilisateur.getId() : null)
                    .referenceOperation("TRANSFERT-" + transfertId)
                    .details(detailsEvt)
                    .build();
            evenementTracabiliteService.enregistrer(evt);
        }

        if (transfert.getDateReception() == null) {
            transfert.setDateReception(LocalDateTime.now());
        }
        transfert.setStatut(StatutTransfert.RECU_PARTIELLEMENT);
        transfertRepository.save(transfert);
    }

    public List<DetailLotTransfert> afficherDetailsLotsTransfert(Long transfertId) {
        return detailLotTransfertRepository
                .findByLigneTransfert_Transfert_Id(transfertId);
    }

    @Transactional
    public void modifierDemandeEtPreparer(
            Long transfertId,
            List<LigneTransfertDTO> lignesDTO,
            List<DetailLotTransfertDTO> detailsDTO) {

        Transfert transfert = transfertRepository.findById(transfertId)
                .orElseThrow(() -> new RuntimeException("Transfert introuvable."));

        if (transfert.getStatut() != StatutTransfert.APPROUVE
                && transfert.getStatut() != StatutTransfert.EN_PREPARATION) {
            throw new RuntimeException(
                    "Ce transfert ne peut plus être modifié.");
        }

        if (lignesDTO == null || lignesDTO.isEmpty()) {
            throw new RuntimeException(
                    "La demande doit contenir au moins un produit.");
        }

        // Vérifier et reconstruire les lignes de produits demandés
        List<LigneTransfert> nouvellesLignes = new ArrayList<>();

        for (LigneTransfertDTO dto : lignesDTO) {

            if (dto.getProduitId() == null || dto.getQuantiteDemandee() <= 0) {
                throw new RuntimeException(
                        "Chaque produit doit avoir une quantité positive.");
            }

            Produit produit = produitRepository.findById(dto.getProduitId())
                    .orElseThrow(() -> new RuntimeException("Produit introuvable."));

            LigneTransfert ligne = new LigneTransfert();
            ligne.setProduit(produit);
            ligne.setQuantiteDemandee(dto.getQuantiteDemandee());
            ligne.setTransfert(transfert);

            nouvellesLignes.add(ligne);
        }

        // Supprimer les anciens détails avant de remplacer les lignes
        detailLotTransfertRepository
                .deleteByLigneTransfert_Transfert_Id(transfertId);

        transfert.getLignes().clear();
        transfert.getLignes().addAll(nouvellesLignes);

        transfertRepository.saveAndFlush(transfert);

        // Recréer la préparation à partir des nouvelles lignes et quantités
        preparerTransfert(transfertId, detailsDTO);
    }

    @Transactional
    public void modifierPreparation(
            Long transfertId,
            List<DetailLotTransfertDTO> detailsDTO) {

        Transfert transfert = transfertRepository.findById(transfertId)
                .orElseThrow(() ->
                        new RuntimeException("Transfert introuvable."));

        // Autoriser la modification dans ces deux statuts
        if (transfert.getStatut() != StatutTransfert.APPROUVE
                && transfert.getStatut() != StatutTransfert.EN_PREPARATION) {

            throw new RuntimeException(
                    "La préparation ne peut plus être modifiée pour ce transfert.");
        }

        if (detailsDTO == null || detailsDTO.isEmpty()) {
            throw new RuntimeException(
                    "Vous devez sélectionner au moins un lot.");
        }

        // Regrouper les quantités par produit
        Map<Long, Integer> quantitesParProduit = new HashMap<>();

        List<DetailLotTransfert> nouveauxDetails = new ArrayList<>();

        for (DetailLotTransfertDTO dto : detailsDTO) {

            if (dto.getLotId() == null || dto.getQuantiteExpediee() < 0) {
                throw new RuntimeException("Données de lot invalides.");
            }

            // Ignorer les lots dont la quantité est égale à zéro
            if (dto.getQuantiteExpediee() == 0) {
                continue;
            }

            Lot lot = lotRepository.findById(dto.getLotId())
                    .orElseThrow(() ->
                            new RuntimeException("Lot introuvable."));

            // Vérifier que le lot appartient au dépôt d'origine
            Stock stock = stockRepository
                    .findByDepot_IdAndLot_Id(
                            transfert.getOrigine().getId(),
                            lot.getId())
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Ce lot n'appartient pas au dépôt d'origine."));

            if (lot.getStatut() != StatutLot.DISPONIBLE) {
                throw new RuntimeException(
                        "Le lot " + lot.getNumeroLot() + " n'est pas disponible.");
            }

            if (lot.getDatePeremption() != null
                    && lot.getDatePeremption().isBefore(LocalDate.now())) {
                throw new RuntimeException(
                        "Le lot " + lot.getNumeroLot() + " est périmé.");
            }

            int disponible =
                    stock.getQuantitePhysique() - stock.getQuantiteReservee();

            if (dto.getQuantiteExpediee() > disponible) {
                throw new RuntimeException(
                        "Stock insuffisant pour le lot " + lot.getNumeroLot()
                                + ". Quantité disponible : " + disponible);
            }

            // Vérifier que le produit du lot figure dans la demande
            LigneTransfert ligneCorrespondante = transfert.getLignes()
                    .stream()
                    .filter(ligne ->
                            ligne.getProduit().getId().equals(
                                    lot.getProduit().getId()))
                    .findFirst()
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Le produit du lot " + lot.getNumeroLot()
                                            + " ne figure pas dans la demande."));

            // Cumuler les quantités préparées par produit
            Long produitId = lot.getProduit().getId();

            int total = quantitesParProduit.getOrDefault(produitId, 0)
                    + dto.getQuantiteExpediee();

            if (total > ligneCorrespondante.getQuantiteDemandee()) {
                throw new RuntimeException(
                        "La quantité préparée dépasse la quantité demandée pour : "
                                + lot.getProduit().getDesignation());
            }

            quantitesParProduit.put(produitId, total);

            DetailLotTransfert detail = new DetailLotTransfert();
            detail.setLigneTransfert(ligneCorrespondante);
            detail.setLot(lot);
            detail.setQuantiteExpediee(dto.getQuantiteExpediee());
            detail.setQuantiteRecue(0);

            nouveauxDetails.add(detail);
        }

        if (nouveauxDetails.isEmpty()) {
            throw new RuntimeException(
                    "Vous devez indiquer une quantité positive pour au moins un lot.");
        }

        // Supprimer l'ancienne préparation
        detailLotTransfertRepository
                .deleteByLigneTransfert_Transfert_Id(transfertId);

        // Enregistrer la nouvelle préparation
        detailLotTransfertRepository.saveAll(nouveauxDetails);

        // Mettre à jour le statut
        transfert.setStatut(StatutTransfert.EN_PREPARATION);

        transfertRepository.save(transfert);
    }
}
