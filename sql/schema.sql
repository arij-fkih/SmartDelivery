CREATE DATABASE IF NOT EXISTS smartdelivery CHARACTER SET utf8mb4;
USE smartdelivery;

CREATE TABLE client (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(50) NOT NULL,
  prenom VARCHAR(50) NOT NULL,
  telephone VARCHAR(20) NOT NULL,
  adresse VARCHAR(200) NOT NULL
);

CREATE TABLE colis (
  id INT AUTO_INCREMENT PRIMARY KEY,
  reference VARCHAR(30) NOT NULL UNIQUE,
  poids DECIMAL(6,2) NOT NULL CHECK (poids > 0),
  destination VARCHAR(200) NOT NULL,
  date_expedition DATE NOT NULL,
  client_id INT NOT NULL,
  FOREIGN KEY (client_id) REFERENCES client(id)
);

CREATE TABLE livreur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  matricule VARCHAR(20) NOT NULL UNIQUE,
  nom VARCHAR(50) NOT NULL,
  telephone VARCHAR(20) NOT NULL,
  zone VARCHAR(100) NOT NULL
);

CREATE TABLE statut_livraison (
  code VARCHAR(20) PRIMARY KEY,
  libelle VARCHAR(30) NOT NULL
);

INSERT INTO statut_livraison VALUES
 ('EN_ATTENTE','En attente'), ('EN_COURS','En cours'),
 ('LIVREE','Livrée'), ('ECHOUEE','Échouée');

CREATE TABLE livraison (
  id INT AUTO_INCREMENT PRIMARY KEY,
  colis_id INT NOT NULL,
  livreur_id INT NOT NULL,
  date_prevue DATE NOT NULL,
  date_livraison DATETIME NULL,
  statut VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
  FOREIGN KEY (colis_id) REFERENCES colis(id),
  FOREIGN KEY (livreur_id) REFERENCES livreur(id),
  FOREIGN KEY (statut) REFERENCES statut_livraison(code)
);

CREATE TABLE historique_statut (
  id INT AUTO_INCREMENT PRIMARY KEY,
  livraison_id INT NOT NULL,
  statut VARCHAR(20) NOT NULL,
  date_changement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (livraison_id) REFERENCES livraison(id),
  FOREIGN KEY (statut) REFERENCES statut_livraison(code)
);
