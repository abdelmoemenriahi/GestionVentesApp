# GestionVentesApp

Application web de gestion commerciale (clients, produits, commandes, bons de livraison, factures, règlements) — projet JEE de fin de semestre.

**Technologies** : Java / Jakarta EE 11, Servlets, JSP + JSTL, JavaBeans, JDBC, SQL Server, Tomcat 11, Maven. Pas de framework (ni Spring, ni Hibernate/JPA).

## Architecture (MVC)

| Couche | Package / dossier | Rôle |
|---|---|---|
| Modèle | `model` | JavaBeans (Client, Commande, Facture, ...) |
| Accès aux données | `dao` | Requêtes JDBC (`PreparedStatement`), transactions |
| Contrôleurs | `controller` | Servlets : lisent la requête, appellent les DAO, choisissent la vue |
| Filtre | `filter` | `AuthFilter` : connexion obligatoire + contrôle des rôles |
| Utilitaires | `util` | `DBConnection`, `PasswordUtil` (SHA-256), `Constantes`, `RegleMetierException` |
| Vues | `WEB-INF/views` | JSP (affichage uniquement, aucun SQL) |

## Installation

### 1. Base de données
Dans SSMS (ou `sqlcmd`), exécuter dans cet ordre, dossier `database/` :
1. `schema.sql` : crée la base `ventes_db`, les tables, séquences et contraintes
2. `setup_login.sql` : crée le compte SQL `ventes_user` (remplacer `CHANGE_ME` par un mot de passe)
3. `seed.sql` : comptes et données de test

Le serveur SQL doit accepter les connexions TCP (SQL Server Configuration Manager) et l'authentification SQL Server.

### 2. Configuration
Copier `src/main/resources/db.properties.example` vers `src/main/resources/db.properties`, puis adapter l'URL (port, nom d'instance) et le mot de passe. Ce fichier n'est pas versionné (`.gitignore`).

### 3. Lancement
Ouvrir le projet dans NetBeans, puis Clean and Build, puis Run sur Tomcat 11. Adresse : `http://localhost:8081/GestionVentesApp/` (le port dépend de votre Tomcat).

## Comptes de test (mot de passe : `1234`)

| Rôle | Email | Accès |
|---|---|---|
| ADMIN | admin@gestionventes.test | tout, y compris la gestion des utilisateurs |
| COMMERCIAL | commercial@gestionventes.test | clients, produits, commandes |
| MAGASINIER | magasinier@gestionventes.test | produits, commandes (lecture), livraisons |
| COMPTABLE | comptable@gestionventes.test | factures, règlements |

## Règles métier principales
- Numéros de documents générés par séquence SQL : `CMD-`, `BL-`, `FAC-` + année + 5 chiffres.
- Montants en `BigDecimal` / `DECIMAL(12,3)`. Prix et TVA sont recopiés dans les lignes de commande et de facture.
- Livraisons partielles : quantité livrée = somme des lignes de BL émis. Le stock diminue à la création du BL.
- Une facture peut regrouper plusieurs BL d'un même client ; on ne facture jamais plus que ce qui est livré.
- Un règlement doit être strictement positif et ne peut pas dépasser le reste à payer ; le statut de la facture (`NON_REGLEE`, `PARTIELLEMENT_REGLEE`, `REGLEE`) est mis à jour dans la même transaction.
- Les documents ne sont jamais supprimés : ils sont annulés (changement de statut). Une facture avec règlements ne peut pas être annulée.
- Les opérations sensibles (BL, facture, règlement) utilisent des transactions et des verrous (`UPDLOCK`).
- Mots de passe stockés sous forme de hash SHA-256.
