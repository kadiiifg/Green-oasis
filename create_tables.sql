-- ============================================================
-- GREEN OASIS – Script de création des tables
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    prenom VARCHAR(100) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS parcelles (
    id_parcelle INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT NOT NULL,
    nom VARCHAR(100) NOT NULL,
    surface DECIMAL(10,2),
    type_sol VARCHAR(50),
    adresse VARCHAR(255),
    FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS plantes (
    id_plante INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    espece VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS parcelle_plantes (
    id_parcelle INT,
    id_plante INT,
    PRIMARY KEY (id_parcelle, id_plante),
    FOREIGN KEY (id_parcelle) REFERENCES parcelles(id_parcelle) ON DELETE CASCADE,
    FOREIGN KEY (id_plante) REFERENCES plantes(id_plante) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS capteurs (
    id_capteur INT AUTO_INCREMENT PRIMARY KEY,
    id_parcelle INT NOT NULL UNIQUE,
    type VARCHAR(50) NOT NULL,
    seuil_min DECIMAL(10,2) NOT NULL,
    seuil_max DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_parcelle) REFERENCES parcelles(id_parcelle) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS alertes (
    id_alerte INT AUTO_INCREMENT PRIMARY KEY,
    id_capteur INT NOT NULL,
    id_parcelle INT NOT NULL,
    message VARCHAR(255) NOT NULL,
    date_alerte DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_capteur) REFERENCES capteurs(id_capteur) ON DELETE CASCADE,
    FOREIGN KEY (id_parcelle) REFERENCES parcelles(id_parcelle) ON DELETE CASCADE
);

-- Données initiales
INSERT INTO users (prenom, nom, email, password) VALUES
    ('Ilyas', 'Kadi', 'ilyas@greenoasis.fr', 'toto');

INSERT INTO plantes (nom, espece) VALUES
    ('Tomate', 'Solanum lycopersicum'),
    ('Courgette', 'Cucurbita pepo'),
    ('Basilic', 'Ocimum basilicum');