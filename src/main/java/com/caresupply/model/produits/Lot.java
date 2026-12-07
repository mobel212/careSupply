package com.caresupply.model.produits;

import jakarta.persistence.* ;

import java.io.Serializable;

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


}
