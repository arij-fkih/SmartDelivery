-- Données de démonstration : à exécuter UNE SEULE FOIS, après schema.sql
USE smartdelivery;
START TRANSACTION;

INSERT INTO client (nom, prenom, telephone, adresse) VALUES ('Ben Salah','Amine','22111222','Tunis');
SET @c1 = LAST_INSERT_ID();
INSERT INTO client (nom, prenom, telephone, adresse) VALUES ('Trabelsi','Sana','55333444','Sousse');
SET @c2 = LAST_INSERT_ID();

INSERT INTO livreur (matricule, nom, telephone, zone) VALUES ('LIV-D01','Karim Jlassi','98111000','Tunis');
SET @v1 = LAST_INSERT_ID();
INSERT INTO livreur (matricule, nom, telephone, zone) VALUES ('LIV-D02','Mehdi Gharbi','97222000','Sousse');
SET @v2 = LAST_INSERT_ID();

INSERT INTO colis (reference, poids, destination, date_expedition, client_id)
VALUES ('DEMO-001', 2.50, 'Tunis', CURDATE() - INTERVAL 5 DAY, @c1);
SET @p1 = LAST_INSERT_ID();
INSERT INTO colis (reference, poids, destination, date_expedition, client_id)
VALUES ('DEMO-002', 8.00, 'Sousse', CURDATE() - INTERVAL 3 DAY, @c2);
SET @p2 = LAST_INSERT_ID();
INSERT INTO colis (reference, poids, destination, date_expedition, client_id)
VALUES ('DEMO-003', 1.20, 'Ariana', CURDATE() - INTERVAL 1 DAY, @c1);
SET @p3 = LAST_INSERT_ID();

INSERT INTO livraison (colis_id, livreur_id, date_prevue, date_livraison, statut)
VALUES (@p1, @v1, CURDATE() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, 'LIVREE');
SET @l1 = LAST_INSERT_ID();
INSERT INTO livraison (colis_id, livreur_id, date_prevue, statut)
VALUES (@p2, @v2, CURDATE(), 'EN_COURS');
SET @l2 = LAST_INSERT_ID();
INSERT INTO livraison (colis_id, livreur_id, date_prevue, statut)
VALUES (@p3, @v1, CURDATE(), 'EN_ATTENTE');
SET @l3 = LAST_INSERT_ID();

INSERT INTO historique_statut (livraison_id, statut, date_changement) VALUES
 (@l1,'EN_ATTENTE', NOW() - INTERVAL 4 DAY),
 (@l1,'EN_COURS',   NOW() - INTERVAL 3 DAY),
 (@l1,'LIVREE',     NOW() - INTERVAL 2 DAY),
 (@l2,'EN_ATTENTE', NOW() - INTERVAL 1 DAY),
 (@l2,'EN_COURS',   NOW()),
 (@l3,'EN_ATTENTE', NOW());

COMMIT;
