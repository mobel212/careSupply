package com.caresupply.model.acteurs;


import com.caresupply.model.enums.RoleUtlisateur;
import com.caresupply.model.transfert.Transfert;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;
    @Column(nullable = false)
    private String nom;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String motDePasseHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleUtlisateur role ;
    @Column
    private Boolean actif;

    @OneToMany(mappedBy = "utilisateur")
    private List<Transfert> transferts;


}
