-- =============================================================
-- ReparTex — Script d'initialisation de la base de données
-- Exécuté automatiquement par PostgreSQL au premier lancement
-- du conteneur (dossier /docker-entrypoint-initdb.d).
-- =============================================================

-- -------------------------------------------------------------
-- Table : atelier
-- Un atelier de couture qui prend en charge des réparations.
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS atelier (
    id          BIGSERIAL    PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    ville       VARCHAR(100) NOT NULL,
    telephone   VARCHAR(20),
    email       VARCHAR(150) UNIQUE
);

-- -------------------------------------------------------------
-- Table : demande_reparation (entité principale — CRUD complet)
-- Une demande de réparation déposée par un client.
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS demande_reparation (
    id                  BIGSERIAL    PRIMARY KEY,
    nom_client          VARCHAR(100) NOT NULL,
    email_client        VARCHAR(150) NOT NULL,
    type_vetement       VARCHAR(30)  NOT NULL
        CHECK (type_vetement IN ('TSHIRT', 'PANTALON', 'JEAN', 'ROBE', 'VESTE', 'MANTEAU', 'AUTRE')),
    type_degat          VARCHAR(30)  NOT NULL
        CHECK (type_degat IN ('BOUTON', 'OURLET', 'COUTURE', 'FERMETURE_ECLAIR', 'TROU', 'AJUSTEMENT')),
    description         TEXT,
    statut              VARCHAR(20)  NOT NULL DEFAULT 'DEPOSEE'
        CHECK (statut IN ('DEPOSEE', 'ACCEPTEE', 'EN_COURS', 'TERMINEE', 'ANNULEE')),
    prix_estime         NUMERIC(8,2) CHECK (prix_estime >= 0),
    delai_estime_jours  INTEGER      CHECK (delai_estime_jours >= 0),
    score_difficulte    INTEGER      CHECK (score_difficulte BETWEEN 1 AND 5),
    date_depot          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atelier_id          BIGINT       REFERENCES atelier(id) ON DELETE SET NULL
);

-- Index pour accélérer les filtres fréquents
CREATE INDEX IF NOT EXISTS idx_demande_statut  ON demande_reparation(statut);
CREATE INDEX IF NOT EXISTS idx_demande_atelier ON demande_reparation(atelier_id);

-- -------------------------------------------------------------
-- Données de test
-- -------------------------------------------------------------
INSERT INTO atelier (nom, ville, telephone, email) VALUES
    ('Atelier Fil d''Or',       'Tunis',  '71 000 001', 'contact@fildor.tn'),
    ('Couture Express Ariana',  'Ariana', '71 000 002', 'express@couture-ariana.tn'),
    ('L''Aiguille de Sousse',   'Sousse', '73 000 003', 'aiguille@sousse.tn');

INSERT INTO demande_reparation
    (nom_client, email_client, type_vetement, type_degat, description, statut,
     prix_estime, delai_estime_jours, score_difficulte, atelier_id)
VALUES
    ('Sarra Ben Ali',  'sarra@example.com',  'JEAN',     'FERMETURE_ECLAIR', 'Fermeture cassée, jean épais',        'EN_COURS', 18.00, 2, 3, 1),
    ('Youssef Trabelsi','youssef@example.com','PANTALON', 'OURLET',           'Raccourcir de 3 cm',                  'ACCEPTEE', 8.00,  1, 1, 2),
    ('Meriem Gharbi',  'meriem@example.com', 'ROBE',     'COUTURE',          'Couture latérale décousue',           'DEPOSEE',  12.00, 2, 2, NULL),
    ('Ahmed Jlassi',   'ahmed@example.com',  'VESTE',    'BOUTON',           'Deux boutons manquants',              'TERMINEE', 5.00,  1, 1, 1),
    ('Nour Hammami',   'nour@example.com',   'MANTEAU',  'TROU',             'Petit trou près de la poche, laine',  'DEPOSEE',  22.00, 4, 4, NULL),
    ('Ines Mansour',   'ines@example.com',   'TSHIRT',   'AJUSTEMENT',       'Reprendre à la taille',               'ANNULEE',  10.00, 2, 2, 3);
