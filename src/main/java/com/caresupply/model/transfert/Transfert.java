package com.caresupply.model.transfert;

import com.caresupply.model.acteurs.Utilisateur;
import com.caresupply.model.enums.StatutTransfert;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "transfert")
public class Transfert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id ;
    @Column(nullable = false)
    private LocalDate dateDemande ;

    @Column(nullable = false)
    private LocalDate dateExpiration ;
    @Column(nullable = false)
    private LocalDate dateReception ;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutTransfert statut ;
    @ManyToOne
    @JoinColumn(name = "utilisateur")
    private Utilisateur utilisateur ;

}
