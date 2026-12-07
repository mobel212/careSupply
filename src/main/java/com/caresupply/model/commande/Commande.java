package com.caresupply.model.commande;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Commande")
public class Commande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate dateCommande;
    private LocalDate dateLivraison;
    @Enumerated(EnumType.STRING)
    private  statutCommande statut ;
    private Double montantTotal;



}

