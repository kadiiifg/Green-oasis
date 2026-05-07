-- ============================================================
-- GREEN OASIS — Script de création des tables
-- Projet SIRIUS ING1 — EPISEN UPEC
-- ============================================================

-- Table principale utilisée dans le code Java (compatibilité)
CREATE TABLE IF NOT EXISTS plants (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100),
    species VARCHAR(100)
);

-- ============================================================
-- STRUCTURE PRINCIPALE (MCD complet)
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id_user   INT AUTO_INCREMENT PRIMARY KEY,
    nom       VARCHAR(100)  NOT NULL,
    email     VARCHAR(100)  NOT NULL UNIQUE,
    role      ENUM('utilisateur', 'programmeur') DEFAULT 'utilisateur'
);

CREATE TABLE IF NOT EXISTS JARDIN (
    id_jardin      INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100),
    adresse        VARCHAR(100),
    date_creation  DATE,
    superficie     DECIMAL(10,2)
);

CREATE TABLE IF NOT EXISTS PARCELLE (
    id_parcelle     INT AUTO_INCREMENT PRIMARY KEY,
    nom             VARCHAR(100),
    surface         DECIMAL(10,2),
    type_sol        VARCHAR(50),
    date_plantation DATE,
    id_jardin       INT NOT NULL,
    FOREIGN KEY (id_jardin) REFERENCES JARDIN(id_jardin)
);

CREATE TABLE IF NOT EXISTS plantes (
    id_plantes           INT AUTO_INCREMENT PRIMARY KEY,
    nom                  VARCHAR(50),
    espece               VARCHAR(50),
    type_de_sol_preferer VARCHAR(50),
    besoin_eau           DOUBLE
);

CREATE TABLE IF NOT EXISTS capteurs (
    id_capteur        INT AUTO_INCREMENT PRIMARY KEY,
    reference         VARCHAR(50),
    type              VARCHAR(50),
    modele            VARCHAR(100),
    date_installation DATE,
    activite          BOOLEAN,
    id_parcelle       INT NOT NULL,
    FOREIGN KEY (id_parcelle) REFERENCES PARCELLE(id_parcelle)
);

CREATE TABLE IF NOT EXISTS seuil (
    id_seuil     INT AUTO_INCREMENT PRIMARY KEY,
    type_capteur VARCHAR(50),
    valeur_min   DECIMAL(10,2),
    valeur_max   DECIMAL(10,2),
    id_capteur   INT NOT NULL,
    FOREIGN KEY (id_capteur) REFERENCES capteurs(id_capteur)
);

CREATE TABLE IF NOT EXISTS releves (
    id_releve   INT AUTO_INCREMENT PRIMARY KEY,
    date_releve DATETIME,
    id_capteur  INT NOT NULL,
    id_parcelle INT NOT NULL,
    FOREIGN KEY (id_capteur)  REFERENCES capteurs(id_capteur),
    FOREIGN KEY (id_parcelle) REFERENCES PARCELLE(id_parcelle)
);

CREATE TABLE IF NOT EXISTS historiques (
    id_historique  INT AUTO_INCREMENT PRIMARY KEY,
    date_analyse   DATE,
    type_analyse   VARCHAR(100),
    resultat       VARCHAR(200),
    recommandation VARCHAR(200),
    id_parcelle    INT NOT NULL,
    FOREIGN KEY (id_parcelle) REFERENCES PARCELLE(id_parcelle)
);

CREATE TABLE IF NOT EXISTS alertes (
    id_alerte     INT AUTO_INCREMENT PRIMARY KEY,
    date_alerte   DATETIME,
    message       VARCHAR(50),
    seuil_atteint DECIMAL(10,2),
    id_releve     INT NOT NULL,
    id_parcelle   INT NOT NULL,
    FOREIGN KEY (id_releve)   REFERENCES releves(id_releve),
    FOREIGN KEY (id_parcelle) REFERENCES PARCELLE(id_parcelle)
);

CREATE TABLE IF NOT EXISTS cultiver (
    id_parcelle INT,
    id_plantes  INT,
    PRIMARY KEY (id_parcelle, id_plantes),
    FOREIGN KEY (id_parcelle) REFERENCES PARCELLE(id_parcelle),
    FOREIGN KEY (id_plantes)  REFERENCES plantes(id_plantes)
);

-- ============================================================
-- DONNÉES DE TEST
-- ============================================================

INSERT INTO users (nom, email, role) VALUES
    ('Ilyas',  'ilyas@greenoasis.fr',  'programmeur'),
    ('Amine',  'amine@greenoasis.fr',  'programmeur'),
    ('Yahya',  'yahya@greenoasis.fr',  'programmeur'),
    ('Alice',  'alice@greenoasis.fr',  'utilisateur'),
    ('Bob',    'bob@greenoasis.fr',    'utilisateur');

INSERT INTO JARDIN (nom, adresse, date_creation, superficie) VALUES
    ('Jardin Nord', '12 rue des Lilas, Créteil', '2024-01-01', 800.00);

INSERT INTO PARCELLE (nom, surface, type_sol, date_plantation, id_jardin) VALUES
    ('Parcelle A', 120.00, 'argileux', '2024-03-15', 1),
    ('Parcelle B',  80.00, 'limoneux', '2024-04-01',  1);

INSERT INTO plantes (nom, espece, type_de_sol_preferer, besoin_eau) VALUES
    ('Tomate',    'Solanum lycopersicum', 'limoneux', 3.5),
    ('Courgette', 'Cucurbita pepo',       'argileux', 2.8),
    ('Basilic',   'Ocimum basilicum',     'argileux', 1.5);

INSERT INTO capteurs (reference, type, modele, date_installation, activite, id_parcelle) VALUES
    ('C-01', 'humidite',    'SensorPro H1', '2024-03-15', true, 1),
    ('C-02', 'temperature', 'SensorPro T2', '2024-03-15', true, 1),
    ('C-03', 'sol',         'SensorPro S1', '2024-04-01', true, 1),
    ('C-04', 'humidite',    'SensorPro H1', '2024-04-01', true, 2);

INSERT INTO seuil (type_capteur, valeur_min, valeur_max, id_capteur) VALUES
    ('humidite',    40.00, 80.00, 1),
    ('temperature', 15.00, 30.00, 2),
    ('sol',          6.00,  7.50, 3),
    ('humidite',    40.00, 80.00, 4);

-- ============================================================
-- ABONNEMENTS NOTIFICATIONS
-- ============================================================

CREATE TABLE IF NOT EXISTS abonnes (
    id_abonne   INT AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(100) NOT NULL UNIQUE,
    active      BOOLEAN DEFAULT TRUE,
    date_abonne DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- DONNÉES DE TEST
-- ============================================================

INSERT INTO abonnes (email, active) VALUES
    ('ilyas@greenoasis.fr',  TRUE),
    ('amine@greenoasis.fr',  TRUE),
    ('yahya@greenoasis.fr',  TRUE),
    ('alice@greenoasis.fr',  TRUE),
    ('bob@greenoasis.fr',    TRUE);

INSERT INTO cultiver (id_parcelle, id_plantes) VALUES
    (1, 1), -- Parcelle A : Tomate
    (1, 2), -- Parcelle A : Courgette
    (1, 3), -- Parcelle A : Basilic
    (2, 1); -- Parcelle B : Tomate