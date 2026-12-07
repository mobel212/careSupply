package com.caresupply.model.produits;


import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "produitOrdinaire")
public class ProduitOrdinaire implements Serializable {
    @Id
    @GeneratedValue
    @OneToOne(mappedBy = "produit")
    private String code;

    @Column(nullable = false)
    private String designation;

    @Column(nullable = false)
    private String categorie;

    @Column(nullable = false)
    private String fabriquant;

    @Column(nullable = false)
    private String dosage;

    @Column(nullable=false)
    private Double prix ;

    @Column(nullable = false)
    private LocalDate dateFabrication;

    @Column(nullable = false)
    private LocalDate datePeremption;

    @Column(nullable = false)
    private String statut;



}
