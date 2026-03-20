-- Table principale utilisée dans le code Java
CREATE TABLE IF NOT EXISTS plants (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100),
    species VARCHAR(100)
);

-- Tables du MCD complet (Amine)
CREATE TABLE IF NOT EXISTS JARDIN (
    id_jardin      INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100),
    adresse        VARCHAR(100),
    date_creation  DATE,
    superficie     DECIMAL(10,2)
);

CREATE TABLE IF NOT EXISTS PARCELLE (
    id_parcelle    INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100),
    surface        DECIMAL(10,2),
    type_sol       VARCHAR(50),
    date_plantation DATE,
    id_jardin      INT NOT NULL,
    FOREIGN KEY (id_jardin) REFERENCES JARDIN(id_jardin)
);

CREATE TABLE IF NOT EXISTS plantes (
    id_plantes              INT AUTO_INCREMENT PRIMARY KEY,
    nom                     VARCHAR(50),
    espece                  VARCHAR(50),
    type_de_sol_preferer    VARCHAR(50),
    besoin_eau              DOUBLE
);

CREATE TABLE IF NOT EXISTS capteurs (
    id_capteur         INT AUTO_INCREMENT PRIMARY KEY,
    reference          VARCHAR(50),
    type               VARCHAR(50),
    modele             VARCHAR(100),
    date_installation  DATE,
    activite           BOOLEAN,
    id_parcelle        INT NOT NULL,
    FOREIGN KEY (id_parcelle) REFERENCES PARCELLE(id_parcelle)
);

CREATE TABLE IF NOT EXISTS seuil (
    id_seuil       INT AUTO_INCREMENT PRIMARY KEY,
    type_capteur   VARCHAR(50),
    valeur_min     DECIMAL(10,2),
    valeur_max     DECIMAL(10,2),
    id_capteur     INT NOT NULL,
    FOREIGN KEY (id_capteur) REFERENCES capteurs(id_capteur)
);

CREATE TABLE IF NOT EXISTS releves (
    id_releve    INT AUTO_INCREMENT PRIMARY KEY,
    date_releve  DATETIME,
    id_capteur   INT NOT NULL,
    id_parcelle  INT NOT NULL,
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
    id_alerte      INT AUTO_INCREMENT PRIMARY KEY,
    date_alerte    DATETIME,
    message        VARCHAR(50),
    seuil_atteint  DECIMAL(10,2),
    id_releve      INT NOT NULL,
    id_parcelle    INT NOT NULL,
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
