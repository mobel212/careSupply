package ma.caresupply.services.dashboards;

import ma.caresupply.dto.dashboards.AdminDashboardDTO;
import ma.caresupply.dto.dashboards.AcheteurDashboardDTO;
import ma.caresupply.model.enums.Role;
import ma.caresupply.model.enums.StatutCommande;
import ma.caresupply.model.enums.StatutLot;
import ma.caresupply.model.enums.StatutReception;
import ma.caresupply.model.enums.StatutTransfert;
import ma.caresupply.repository.*;
import ma.caresupply.repository.mongo.EvenementTracabiliteRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final UtilisateurRepository utilisateurs;
    private final EtablissementRepository etablissements;
    private final FournisseurRepository fournisseurs;
    private final CommandeRepository commandes;
    private final ReceptionRepository receptions;
    private final StockRepository stocks;
    private final TransfertRepository transferts;
    private final MouvementStockRepository mouvements;
    private final LotRepository lots;
    private final ControleQualiteRepository controles;
    private final RappelLotRepository rappels;
    private final AuditRepository auditOperations;
    private final EvenementTracabiliteRepo evenements;

    public DashboardService(UtilisateurRepository utilisateurs, EtablissementRepository etablissements,
            FournisseurRepository fournisseurs, CommandeRepository commandes, ReceptionRepository receptions,
            StockRepository stocks, TransfertRepository transferts, MouvementStockRepository mouvements,
            LotRepository lots, ControleQualiteRepository controles, RappelLotRepository rappels,
            AuditRepository auditOperations, EvenementTracabiliteRepo evenements) {
        this.utilisateurs = utilisateurs; this.etablissements = etablissements; this.fournisseurs = fournisseurs;
        this.commandes = commandes; this.receptions = receptions; this.stocks = stocks; this.transferts = transferts;
        this.mouvements = mouvements; this.lots = lots; this.controles = controles; this.rappels = rappels;
        this.auditOperations = auditOperations; this.evenements = evenements;
    }

    public AdminDashboardDTO administrateur() {
        Map<String, Long> roles = new LinkedHashMap<>();
        for (Role role : Role.values()) roles.put(role.name(), utilisateurs.countByRole(role));
        return new AdminDashboardDTO(utilisateurs.count(), utilisateurs.countByActif(true),
                utilisateurs.countByActif(false), etablissements.count(), fournisseurs.count(), roles,
                utilisateurs.findTop8ByOrderByIdDesc());
    }

    public AcheteurDashboardDTO acheteur() {
        return new AcheteurDashboardDTO(commandes.count(),
                commandes.countByStatutIn(List.of(StatutCommande.VALIDEE, StatutCommande.EN_COURS, StatutCommande.PARTIELLEMENT_LIVREE)),
                commandes.countByStatutIn(List.of(StatutCommande.VALIDEE, StatutCommande.EN_COURS)),
                commandes.countByStatut(StatutCommande.LIVREE), commandes.countByStatut(StatutCommande.ANNULEE),
                commandes.findTop8ByOrderByDateCommandeDesc());
    }

    public DepotDashboard depot(long depotId) {
        return new DepotDashboard(stocks.countByDepot_Id(depotId), stocks.sumDisponibleByDepotId(depotId),
                stocks.countLotsDisponiblesByDepotId(depotId),
                stocks.countExpiringLots(depotId, LocalDate.now(), LocalDate.now().plusDays(30)),
                transferts.countByOrigine_IdAndStatut(depotId, StatutTransfert.DEMANDE),
                transferts.countByOrigine_IdAndStatut(depotId, StatutTransfert.APPROUVE),
                transferts.countByOrigine_IdAndStatut(depotId, StatutTransfert.EN_PREPARATION),
                mouvements.findTop8ByStock_Depot_IdOrderByDateMouvementDesc(depotId),
                receptions.findTop8ByCommande_Depot_IdOrderByDateReceptionDesc(depotId));
    }

    public QualiteDashboard qualite() {
        return new QualiteDashboard(lots.count(), lots.countByStatut(StatutLot.EN_CONTROLE),
                lots.countByStatut(StatutLot.DISPONIBLE), lots.countByStatut(StatutLot.BLOQUE),
                lots.countByStatut(StatutLot.PERIME), lots.countByStatut(StatutLot.RAPPELE),
                controles.findTop8ByOrderByDateControleDesc(), rappels.findTop8ByOrderByDateRappelDesc());
    }

    public PharmacienDashboard pharmacien(long pharmacieId) {
        return new PharmacienDashboard(transferts.countByDestination_Id(pharmacieId),
                transferts.countByDestination_IdAndStatut(pharmacieId, StatutTransfert.DEMANDE),
                transferts.countByDestination_IdAndStatut(pharmacieId, StatutTransfert.APPROUVE),
                transferts.countByDestination_IdAndStatutIn(pharmacieId,
                        List.of(StatutTransfert.EN_PREPARATION, StatutTransfert.EXPEDIE)),
                transferts.countByDestination_IdAndStatut(pharmacieId, StatutTransfert.RECU),
                transferts.countByDestination_IdAndStatut(pharmacieId, StatutTransfert.RECU_PARTIELLEMENT),
                transferts.findTop8ByDestination_IdOrderByDateDemandeDesc(pharmacieId));
    }

    public AuditDashboard auditeur() {
        return new AuditDashboard(utilisateurs.count(), commandes.count(), receptions.count(), transferts.count(),
                mouvements.count(), evenements.count(), evenements.findTop8ByOrderByDateEvenementDesc(),
                mouvements.findTop8ByOrderByDateMouvementDesc());
    }

    public record DepotDashboard(long totalStocks, long quantiteDisponible, long lotsDisponibles,
            long lotsExpirantBientot, long transfertsDemandes, long transfertsEnPreparation,
            long transfertsAExpedier, List<ma.caresupply.model.stock.MouvementStock> mouvementsRecents,
            List<ma.caresupply.model.approvisionnement.Reception> receptionsRecentes) { }
    public record QualiteDashboard(long totalLots, long lotsAControler, long lotsDisponibles,
            long lotsBloques, long lotsPerimes, long lotsRappeles,
            List<ma.caresupply.model.qualite.ControleQualite> controlesRecents,
            List<ma.caresupply.model.qualite.RappelLot> rappelsRecents) { }
    public record PharmacienDashboard(long totalTransferts, long demandes, long approuves,
            long enCours, long recus, long ecarts, List<ma.caresupply.model.transfert.Transfert> recents) { }
    public record AuditDashboard(long utilisateurs, long commandes, long receptions, long transferts,
            long mouvements, long operations, List<ma.caresupply.model.mongo.EvenementTracabilite> operationsRecentes,
            List<ma.caresupply.model.stock.MouvementStock> mouvementsRecents) { }
}
