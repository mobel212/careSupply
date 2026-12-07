package com.caresupply.repository;

import com.caresupply.model.produits.ProduitOrdinaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<ProduitOrdinaire , String> {

    List<ProduitOrdinaire> findAllByDesignation(String designation);

    ProduitOrdinaire findByCode(String code);


}
