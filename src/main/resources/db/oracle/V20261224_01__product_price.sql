-- Run once against Oracle before deploying the updated application.
-- Existing product prices use the latest non-negative unit price recorded for that product.
-- Products without historical order lines receive the valid initial value 0.00.
ALTER TABLE produits ADD (prix NUMBER(12,2) DEFAULT 0 NOT NULL);

UPDATE produits p
   SET p.prix = NVL((
       SELECT MAX(lc.prix_unitaire) KEEP (DENSE_RANK LAST ORDER BY c.date_commande NULLS FIRST, c.id)
         FROM lignes_commande lc
         JOIN commandes c ON c.id = lc.commande_id
        WHERE lc.produit_id = p.id
          AND lc.prix_unitaire IS NOT NULL
          AND lc.prix_unitaire >= 0
   ), 0);

ALTER TABLE produits ADD CONSTRAINT ck_produits_prix_nonneg CHECK (prix >= 0);

-- Fill missing historical line prices without changing any recorded price.
UPDATE lignes_commande lc
   SET lc.prix_unitaire = (SELECT p.prix FROM produits p WHERE p.id = lc.produit_id)
 WHERE lc.prix_unitaire IS NULL;

ALTER TABLE lignes_commande MODIFY (prix_unitaire NOT NULL);

UPDATE commandes c
   SET c.montant_total = (SELECT NVL(SUM(lc.prix_unitaire * lc.quantite_commandee), 0)
                            FROM lignes_commande lc WHERE lc.commande_id = c.id)
 WHERE c.montant_total IS NULL;
COMMIT;
