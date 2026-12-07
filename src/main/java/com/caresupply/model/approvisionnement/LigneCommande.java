package com.caresupply.model.approvisionnement;

import com.caresupply.model.produits.ProduitOrdinaire;
import jakarta.persistence.*;

@Entity
@Table(name = "LigneCommande")
public class LigneCommande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantiteCommande;

    @Column Double prixUnitaire;

    @ManyToOne
    @JoinColumn(name = "commande_id")
    private Commande commande ;

    @ManyToOne
    @JoinColumn(name = "produit_id")
    private ProduitOrdinaire produit ;
}
