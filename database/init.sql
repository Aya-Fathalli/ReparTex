-- =============================================================
-- ReparTex — Script d'initialisation de la base de données
-- Exécuté automatiquement par PostgreSQL au premier lancement
-- du conteneur (dossier /docker-entrypoint-initdb.d).
-- ⚠️ Pour le relancer : docker compose down -v  puis  docker compose up
-- =============================================================

-- -------------------------------------------------------------
-- Table : utilisateur
-- Trois profils : CLIENT (dépose des demandes), ATELIER (l'atelier
-- unique qui réalise les réparations), ADMIN (gère tout).
-- Le mot de passe est stocké haché (BCrypt), jamais en clair.
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS utilisateur (
    id              BIGSERIAL    PRIMARY KEY,
    nom             VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe    VARCHAR(100) NOT NULL,
    role            VARCHAR(20)  NOT NULL DEFAULT 'CLIENT'
        CHECK (role IN ('CLIENT', 'ATELIER', 'ADMIN')),
    date_creation   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- -------------------------------------------------------------
-- Table : demande_reparation (entité principale — CRUD complet)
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
    -- Client qui a déposé la demande (supprimer le compte supprime ses demandes)
    client_id           BIGINT       REFERENCES utilisateur(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_demande_statut ON demande_reparation(statut);
CREATE INDEX IF NOT EXISTS idx_demande_client ON demande_reparation(client_id);

-- -------------------------------------------------------------
-- Comptes de démonstration (mots de passe hachés avec BCrypt)
--   admin@repartex.tn    / admin1234    (ADMIN)
--   atelier@repartex.tn  / atelier1234  (ATELIER)
--   sarra@example.com    / client1234   (CLIENT) — idem pour les autres clients
-- -------------------------------------------------------------
INSERT INTO utilisateur (nom, email, mot_de_passe, role) VALUES
    ('Administrateur',    'admin@repartex.tn',   '$2b$10$pqk7Qjg83g9MldQ4WIL0QuyuUbALyqQxus43YVcm62L8WC7Tytv2K', 'ADMIN'),
    ('Atelier ReparTex',  'atelier@repartex.tn', '$2b$10$ql5WXqq2wNQYDTDuVMZ4XuKtl9dszlzygYp2Rm.vCW34E82/QzYom', 'ATELIER'),
    ('Sarra Ben Ali',     'sarra@example.com',   '$2b$10$K.uKqK58Cut22MuzSBR9sOom8oNSppUqAKmfHrL0vRxgfmaaqnfde', 'CLIENT'),
    ('Youssef Trabelsi',  'youssef@example.com', '$2b$10$K.uKqK58Cut22MuzSBR9sOom8oNSppUqAKmfHrL0vRxgfmaaqnfde', 'CLIENT'),
    ('Meriem Gharbi',     'meriem@example.com',  '$2b$10$K.uKqK58Cut22MuzSBR9sOom8oNSppUqAKmfHrL0vRxgfmaaqnfde', 'CLIENT'),
    ('Nour Hammami',      'nour@example.com',    '$2b$10$K.uKqK58Cut22MuzSBR9sOom8oNSppUqAKmfHrL0vRxgfmaaqnfde', 'CLIENT');

-- -------------------------------------------------------------
-- Demandes de test (tous les statuts sont représentés)
-- -------------------------------------------------------------
INSERT INTO demande_reparation
    (nom_client, email_client, type_vetement, type_degat, description, statut,
     prix_estime, delai_estime_jours, score_difficulte, client_id)
VALUES
    ('Sarra Ben Ali',    'sarra@example.com',   'JEAN',     'FERMETURE_ECLAIR', 'Fermeture cassée, jean épais',       'EN_COURS', 14.00, 3, 3, 3),
    ('Sarra Ben Ali',    'sarra@example.com',   'VESTE',    'BOUTON',           'Deux boutons manquants',             'TERMINEE', 6.50,  1, 1, 3),
    ('Youssef Trabelsi', 'youssef@example.com', 'PANTALON', 'OURLET',           'Raccourcir de 3 cm',                 'ACCEPTEE', 8.00,  1, 1, 4),
    ('Meriem Gharbi',    'meriem@example.com',  'ROBE',     'COUTURE',          'Couture latérale décousue',          'DEPOSEE',  11.00, 2, 2, 5),
    ('Nour Hammami',     'nour@example.com',    'MANTEAU',  'TROU',             'Petit trou près de la poche, laine', 'DEPOSEE',  25.00, 4, 4, 6),
    ('Nour Hammami',     'nour@example.com',    'TSHIRT',   'AJUSTEMENT',       'Reprendre à la taille',              'ANNULEE',  13.50, 3, 3, 6);
