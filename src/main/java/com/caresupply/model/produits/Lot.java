package com.caresupply.model.produits;

import com.caresupply.model.acteurs.Fournisseur;
import jakarta.persistence.* ;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "lots")
public class Lot implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "produit_code" , unique = true)
    private String produit ;

    @Column(nullable = false)
    private int quantite ;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private Fournisseur fournisseur;

    //private distributteur ;

    @Column(nullable=false)
    private Double prixTotal ;

    @Column(nullable = false)
    private LocalDate dateFabrication;

    @Column(nullable = false)
    private LocalDate datePeremption;

    @Column(nullable = false)
    private String statut ;


    @Column
    private String emplacement ;

}
