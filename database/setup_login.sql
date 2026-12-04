-- ============================================================
--  Compte SQL utilise par l'application (a lancer apres schema.sql)
--  Remplacer CHANGE_ME par un vrai mot de passe, puis reporter
--  le meme mot de passe dans src/main/resources/db.properties
-- ============================================================
USE [master];
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'ventes_user')
    CREATE LOGIN [ventes_user] WITH PASSWORD = N'CHANGE_ME', CHECK_POLICY = OFF;
GO

USE [ventes_db_test_test];
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'ventes_user')
    CREATE USER [ventes_user] FOR LOGIN [ventes_user] WITH DEFAULT_SCHEMA = [dbo];
GO

ALTER ROLE [db_owner] ADD MEMBER [ventes_user];
GO
