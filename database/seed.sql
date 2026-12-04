-- ============================================================
--  Donnees de test (a lancer apres schema.sql)
--  Mot de passe des 4 comptes : 1234  (stocke en SHA-256)
-- ============================================================
USE [ventes_db];
GO

INSERT INTO UTILISATEUR (nom, prenom, email, mot_de_passe, role, actif) VALUES
(N'Admin',      N'Test', N'admin@gestionventes.test',      '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'ADMIN',      1),
(N'Commercial', N'Test', N'commercial@gestionventes.test', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'COMMERCIAL', 1),
(N'Magasinier', N'Test', N'magasinier@gestionventes.test', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'MAGASINIER', 1),
(N'Comptable',  N'Test', N'comptable@gestionventes.test',  '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'COMPTABLE',  1);
GO

INSERT INTO CLIENT (raison_sociale, adresse, telephone, email, identifiant_fiscal, actif) VALUES
(N'Société Alpha', N'12 rue de Tunis, Tunis',   '71 000 001', N'contact@alpha.test', '1000001A', 1),
(N'Société Beta',  N'5 avenue Habib Bourguiba, Sousse', '73 000 002', N'contact@beta.test',  '1000002B', 1),
(N'Société Gamma', N'8 rue de la Liberté, Sfax', '74 000 003', N'contact@gamma.test', '1000003C', 1);
GO

INSERT INTO PRODUIT (reference, designation, prix_ht, taux_tva, quantite_stock, actif) VALUES
('PRD-001', N'Clavier USB',        25.000, 19.00, 100, 1),
('PRD-002', N'Souris sans fil',    18.500, 19.00,  80, 1),
('PRD-003', N'Écran 24 pouces',   350.000, 19.00,  20, 1),
('PRD-004', N'Câble HDMI 2 m',      9.900, 19.00, 200, 1),
('PRD-005', N'Ramette papier A4',  12.000,  7.00,  50, 1);
GO
