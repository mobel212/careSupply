package com.caresupply.model.approvisionnement;

import com.caresupply.model.acteurs.Fournisseur;
import com.caresupply.model.enums.statutCommande;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Commande")
public class Commande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDate dateCommande;
    @Column(nullable = false)
    private LocalDate dateLivraison;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private statutCommande statut ;
    @Column(nullable = false)
    private Double montantTotal;

    @ManyToOne
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @OneToMany(mappedBy = "commande" , cascade = CascadeType.ALL)
    private List<LigneCommande> lignes = new ArrayList<>();



}

