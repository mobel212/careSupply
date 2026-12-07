package com.caresupply.repository;

import com.caresupply.model.produits.ProduitOrdinaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProduitRepository extends JpaRepository<ProduitOrdinaire , String> {

}
