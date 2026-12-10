INSERT INTO produits (designation, code, categorie, conditions_conservation, contraintes_distribution, soumis_regles_particulieres)
VALUES
    ('Paracétamol 500mg',        'PARA-500',  'Antalgique',  'Température ambiante (<25°C)', 'Vente libre',              false),
    ('Amoxicilline 1g',          'AMOX-1G',   'Antibiotique','Au frais (2-8°C)',             'Ordonnance obligatoire',   true),
    ('Ibuprofène 400mg',         'IBU-400',   'Anti-inflammatoire','Température ambiante',   'Vente libre',              false),
    ('Insuline rapide',          'INSU-RAP',  'Antidiabétique','Réfrigéré (2-8°C)',           'Chaîne du froid stricte',  true),
    ('Sérum physiologique 0.9%', 'SERUM-09',  'Solution',    'Température ambiante',         'Vente libre',              false)
    ON CONFLICT (code) DO NOTHING;


-- ============================================================
-- Seed: etablissements (Depot + Pharmacie in one table)
-- ============================================================
INSERT INTO etablissements (type_etablissement, nom, adresse, type, actif, numero_autorisation, active)
VALUES
  -- Dépôts
  ('DEPOT', 'Dépôt Central Casablanca', '12 Rue des Entreprises, Zone Industrielle, Casablanca',
   'Dépôt principal', true, NULL, NULL),
  ('DEPOT', 'Dépôt Régional Rabat', '45 Avenue Al Fath, Agdal, Rabat',
   'Dépôt secondaire', true, NULL, NULL),
  ('DEPOT', 'Dépôt Marrakech', '8 Rue Ibn Aicha, Gueliz, Marrakech',
   'Dépôt secondaire', false, NULL, NULL),
  -- Pharmacies
  ('PHARMACIE', 'Pharmacie Al Shifa', '3 Boulevard Mohammed V, Casablanca',
   NULL, NULL, 'PH-CAS-2019-0456', true),
  ('PHARMACIE', 'Pharmacie Ibn Sina', '22 Rue Tarik Ibn Ziad, Rabat',
   NULL, NULL, 'PH-RAB-2020-0781', true),
  ('PHARMACIE', 'Pharmacie Al Amal', '15 Avenue Hassan II, Fès',
   NULL, NULL, 'PH-FES-2018-0234', false);

-- ============================================================
-- Seed: fournisseurs
-- ============================================================
INSERT INTO fournisseurs (nom, adresse, telephone, email)
VALUES
  ('Pharma Distribution SARL', 'Zone Industrielle Aïn Sebaâ, Lot 12, Casablanca', '+212 522 34 56 78', 'contact@pharmadist.ma'),
  ('MedSupply Maroc',          '45 Avenue Al Massira, Rabat',                    '+212 537 12 34 56', 'info@medsupply.ma'),
  ('BioMédic',                 '8 Rue Ibn Battouta, Tanger',                     '+212 539 98 76 54', 'commercial@biomedic.ma'),
  ('Groupe Sanofi Maroc',      'Boulevard Moulay Youssef, Casablanca',           '+212 522 45 67 89', 'commandes@sanofi.ma'),
  ('Labo Atlas',               'Quartier Industriel Sidi Ghanem, Marrakech',     '+212 524 33 22 11', 'ventes@laboatlas.ma');

