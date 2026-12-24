package ma.caresupply.services;

import ma.caresupply.model.acteurs.Depot;
import ma.caresupply.model.acteurs.Fournisseur;
import ma.caresupply.model.approvisionnement.Commande;
import ma.caresupply.model.approvisionnement.LigneCommande;
import ma.caresupply.model.produits.Produit;
import ma.caresupply.repository.CommandeRepository;
import ma.caresupply.repository.DepotRepository;
import ma.caresupply.repository.FournisseurRepository;
import ma.caresupply.repository.ProduitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommandeServicePricingTests {
    private ProduitRepository produitRepository;
    private CommandeService commandeService;

    @BeforeEach
    void setUp() {
        produitRepository = mock(ProduitRepository.class);
        commandeService = new CommandeService(
                mock(CommandeRepository.class),
                mock(FournisseurRepository.class),
                mock(DepotRepository.class),
                produitRepository);
    }

    @Test
    void usesDatabaseProductPriceAndCalculatesTotalForNewOrder() {
        Produit produit = produit(1L, "100.00");
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        Commande soumise = commandeAvecReferences();
        LigneCommande ligne = ligne(1L, null, 2, "9999.99");
        soumise.getLignes().add(ligne);

        Commande preparee = commandeService.preparerCommande(
                soumise, null, new BeanPropertyBindingResult(soumise, "commande"));

        assertNotNull(preparee);
        assertEquals(1, preparee.getLignes().size());
        assertEquals(new BigDecimal("100.00"), preparee.getLignes().get(0).getPrixUnitaire());
        assertEquals(new BigDecimal("200.00"), preparee.getMontantTotal());
        assertSame(produit, preparee.getLignes().get(0).getProduit());
    }

    @Test
    void preservesHistoricalUnitPriceWhenEditingSameProduct() {
        Produit produit = produit(1L, "120.00");
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        Commande existante = commandeAvecReferences();
        LigneCommande ancienne = ligne(1L, 7L, 2, "75.00");
        ancienne.setQuantiteRecue(0);
        ancienne.setCommande(existante);
        existante.getLignes().add(ancienne);

        Commande soumise = commandeAvecReferences();
        soumise.getLignes().add(ligne(1L, 7L, 3, "1.00"));
        Commande preparee = commandeService.preparerCommande(
                soumise, existante, new BeanPropertyBindingResult(soumise, "commande"));

        assertSame(existante, preparee);
        assertEquals(new BigDecimal("75.00"), ancienne.getPrixUnitaire());
        assertEquals(3, ancienne.getQuantiteCommandee());
        assertEquals(new BigDecimal("225.00"), preparee.getMontantTotal());
    }

    @Test
    void usesCurrentProductPriceWhenAnExistingLineChangesProduct() {
        Produit nouveauProduit = produit(2L, "50.00");
        when(produitRepository.findById(2L)).thenReturn(Optional.of(nouveauProduit));
        Commande existante = commandeAvecReferences();
        LigneCommande ancienne = ligne(1L, 7L, 1, "75.00");
        ancienne.setCommande(existante);
        existante.getLignes().add(ancienne);

        Commande soumise = commandeAvecReferences();
        soumise.getLignes().add(ligne(2L, 7L, 3, "1.00"));
        Commande preparee = commandeService.preparerCommande(
                soumise, existante, new BeanPropertyBindingResult(soumise, "commande"));

        assertSame(nouveauProduit, ancienne.getProduit());
        assertEquals(new BigDecimal("50.00"), ancienne.getPrixUnitaire());
        assertEquals(new BigDecimal("150.00"), preparee.getMontantTotal());
    }

    private static Commande commandeAvecReferences() {
        Commande commande = new Commande();
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setId(10L);
        Depot depot = new Depot();
        depot.setId(20L);
        commande.setFournisseur(fournisseur);
        commande.setDepot(depot);
        return commande;
    }

    private static Produit produit(Long id, String prix) {
        Produit produit = new Produit();
        produit.setId(id);
        produit.setPrix(new BigDecimal(prix));
        return produit;
    }

    private static LigneCommande ligne(Long produitId, Long ligneId, int quantite, String prix) {
        LigneCommande ligne = new LigneCommande();
        Produit submittedProduct = new Produit();
        submittedProduct.setId(produitId);
        ligne.setProduit(submittedProduct);
        ligne.setId(ligneId);
        ligne.setQuantiteCommandee(quantite);
        ligne.setPrixUnitaire(new BigDecimal(prix));
        return ligne;
    }
}
