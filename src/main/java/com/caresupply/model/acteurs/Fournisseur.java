package com.caresupply.model.acteurs;

import com.caresupply.model.approvisionnement.Commande;
import com.caresupply.model.produits.Lot;
import jakarta.persistence.* ;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fournisseurs")
public class Fournisseur  implements Serializable {

    @Id
    @GeneratedValue
    private long id ;

    private String nomFournisseur ;

    private String adresse ;

    private String telephone ;

    private String type ; //fournisseur ou fabriquant

    @OneToMany(mappedBy = "fournisseur", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lot> lots = new ArrayList<>();

    @OneToMany(mappedBy = "fournisseur" , cascade = CascadeType.ALL)
    private List<Commande> commandes = new ArrayList<>();
}
