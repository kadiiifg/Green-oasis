-- ============================================================
-- Script SQL - Projet SIRIUS (Green-oasis)
-- A exécuter sur la VM base de données (MySQL)
-- ============================================================

-- Créer la base si elle n'existe pas
CREATE DATABASE IF NOT EXISTS greenoasis_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE greenoasis_db;

-- Table plants (utilisée par le prototype CRUD)
CREATE TABLE IF NOT EXISTS plants (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    species VARCHAR(200) NOT NULL
);

-- Données de test
INSERT INTO plants (name, species) VALUES ('Ficus',   'Ficus elastica');
INSERT INTO plants (name, species) VALUES ('Rosier',  'Rosa canina');
INSERT INTO plants (name, species) VALUES ('Bambou',  'Bambusoideae');

-- Créer l'utilisateur MySQL et lui accorder les droits
-- (si l'utilisateur 'toto' n'existe pas encore)
CREATE USER IF NOT EXISTS 'toto'@'%' IDENTIFIED BY 'toto';
GRANT ALL PRIVILEGES ON greenoasis_db.* TO 'toto'@'%';
FLUSH PRIVILEGES;

-- Vérification
SELECT * FROM plants;
