-- ============================================================
--  GestionVentesApp - schema de la base de donnees (SQL Server)
--  A executer UNE FOIS sur un serveur SQL Server (2019 ou plus).
--  Ordre : 1) schema.sql  2) setup_login.sql  3) seed.sql
-- ============================================================
IF DB_ID(N'ventes_db') IS NULL
    CREATE DATABASE [ventes_db];
GO

USE [ventes_db];
GO

/****** Object:  Sequence [dbo].[seq_bl]    Script Date: 12/4/2026 8:38:44 AM ******/
CREATE SEQUENCE [dbo].[seq_bl] 
 AS [bigint]
 START WITH 1
 INCREMENT BY 1
 MINVALUE -9223372036854775808
 MAXVALUE 9223372036854775807
 CACHE 
GO
/****** Object:  Sequence [dbo].[seq_commande]    Script Date: 12/4/2026 8:38:44 AM ******/
CREATE SEQUENCE [dbo].[seq_commande] 
 AS [bigint]
 START WITH 1
 INCREMENT BY 1
 MINVALUE -9223372036854775808
 MAXVALUE 9223372036854775807
 CACHE 
GO
/****** Object:  Sequence [dbo].[seq_facture]    Script Date: 12/4/2026 8:38:44 AM ******/
CREATE SEQUENCE [dbo].[seq_facture] 
 AS [bigint]
 START WITH 1
 INCREMENT BY 1
 MINVALUE -9223372036854775808
 MAXVALUE 9223372036854775807
 CACHE 
GO
/****** Object:  Table [dbo].[BON_LIVRAISON]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[BON_LIVRAISON](
	[id_bl] [int] IDENTITY(1,1) NOT NULL,
	[numero] [varchar](20) NOT NULL,
	[date_bl] [date] NOT NULL,
	[statut] [varchar](10) NOT NULL,
	[id_commande] [int] NOT NULL,
	[id_utilisateur] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_bl] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
UNIQUE NONCLUSTERED 
(
	[numero] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[CLIENT]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[CLIENT](
	[id_client] [int] IDENTITY(1,1) NOT NULL,
	[raison_sociale] [nvarchar](150) NOT NULL,
	[adresse] [nvarchar](250) NULL,
	[telephone] [varchar](30) NULL,
	[email] [nvarchar](150) NULL,
	[identifiant_fiscal] [varchar](50) NULL,
	[actif] [bit] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_client] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[COMMANDE]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[COMMANDE](
	[id_commande] [int] IDENTITY(1,1) NOT NULL,
	[numero] [varchar](20) NOT NULL,
	[date_commande] [date] NOT NULL,
	[statut] [varchar](25) NOT NULL,
	[id_client] [int] NOT NULL,
	[id_utilisateur] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_commande] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
UNIQUE NONCLUSTERED 
(
	[numero] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[FACTURE]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[FACTURE](
	[id_facture] [int] IDENTITY(1,1) NOT NULL,
	[numero] [varchar](20) NOT NULL,
	[date_facture] [date] NOT NULL,
	[montant_ht] [decimal](12, 3) NOT NULL,
	[montant_tva] [decimal](12, 3) NOT NULL,
	[montant_ttc] [decimal](12, 3) NOT NULL,
	[statut] [varchar](25) NOT NULL,
	[id_client] [int] NOT NULL,
	[id_utilisateur] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_facture] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
UNIQUE NONCLUSTERED 
(
	[numero] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[LIGNE_BL]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[LIGNE_BL](
	[id_ligne_bl] [int] IDENTITY(1,1) NOT NULL,
	[id_bl] [int] NOT NULL,
	[id_ligne_commande] [int] NOT NULL,
	[quantite_livree] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_ligne_bl] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [UQ_lignebl] UNIQUE NONCLUSTERED 
(
	[id_bl] ASC,
	[id_ligne_commande] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[LIGNE_COMMANDE]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[LIGNE_COMMANDE](
	[id_ligne] [int] IDENTITY(1,1) NOT NULL,
	[id_commande] [int] NOT NULL,
	[id_produit] [int] NOT NULL,
	[quantite] [int] NOT NULL,
	[prix_unitaire_ht] [decimal](12, 3) NOT NULL,
	[taux_tva] [decimal](5, 2) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_ligne] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [UQ_lignecmd_produit] UNIQUE NONCLUSTERED 
(
	[id_commande] ASC,
	[id_produit] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[LIGNE_FACTURE]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[LIGNE_FACTURE](
	[id_ligne_facture] [int] IDENTITY(1,1) NOT NULL,
	[id_facture] [int] NOT NULL,
	[id_ligne_bl] [int] NOT NULL,
	[quantite_facturee] [int] NOT NULL,
	[prix_unitaire_ht] [decimal](12, 3) NOT NULL,
	[taux_tva] [decimal](5, 2) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_ligne_facture] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
 CONSTRAINT [UQ_lignefac] UNIQUE NONCLUSTERED 
(
	[id_facture] ASC,
	[id_ligne_bl] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[PRODUIT]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[PRODUIT](
	[id_produit] [int] IDENTITY(1,1) NOT NULL,
	[reference] [varchar](50) NOT NULL,
	[designation] [nvarchar](200) NOT NULL,
	[prix_ht] [decimal](12, 3) NOT NULL,
	[taux_tva] [decimal](5, 2) NOT NULL,
	[quantite_stock] [int] NOT NULL,
	[actif] [bit] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_produit] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
UNIQUE NONCLUSTERED 
(
	[reference] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[REGLEMENT]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[REGLEMENT](
	[id_reglement] [int] IDENTITY(1,1) NOT NULL,
	[date_reglement] [date] NOT NULL,
	[montant] [decimal](12, 3) NOT NULL,
	[mode_paiement] [varchar](30) NOT NULL,
	[reference] [varchar](100) NULL,
	[observation] [nvarchar](500) NULL,
	[id_facture] [int] NOT NULL,
	[id_utilisateur] [int] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_reglement] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[UTILISATEUR]    Script Date: 12/4/2026 8:38:44 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[UTILISATEUR](
	[id_utilisateur] [int] IDENTITY(1,1) NOT NULL,
	[nom] [nvarchar](100) NOT NULL,
	[prenom] [nvarchar](100) NOT NULL,
	[email] [nvarchar](150) NOT NULL,
	[mot_de_passe] [varchar](64) NOT NULL,
	[role] [varchar](20) NOT NULL,
	[actif] [bit] NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[id_utilisateur] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY],
UNIQUE NONCLUSTERED 
(
	[email] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UX_client_identifiant_fiscal]    Script Date: 12/4/2026 8:38:44 AM ******/
CREATE UNIQUE NONCLUSTERED INDEX [UX_client_identifiant_fiscal] ON [dbo].[CLIENT]
(
	[identifiant_fiscal] ASC
)
WHERE ([identifiant_fiscal] IS NOT NULL)
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
ALTER TABLE [dbo].[BON_LIVRAISON] ADD  DEFAULT ('EMIS') FOR [statut]
GO
ALTER TABLE [dbo].[CLIENT] ADD  DEFAULT ((1)) FOR [actif]
GO
ALTER TABLE [dbo].[COMMANDE] ADD  DEFAULT ('BROUILLON') FOR [statut]
GO
ALTER TABLE [dbo].[FACTURE] ADD  DEFAULT ('NON_REGLEE') FOR [statut]
GO
ALTER TABLE [dbo].[PRODUIT] ADD  DEFAULT ((1)) FOR [actif]
GO
ALTER TABLE [dbo].[UTILISATEUR] ADD  DEFAULT ((1)) FOR [actif]
GO
ALTER TABLE [dbo].[BON_LIVRAISON]  WITH CHECK ADD FOREIGN KEY([id_commande])
REFERENCES [dbo].[COMMANDE] ([id_commande])
GO
ALTER TABLE [dbo].[BON_LIVRAISON]  WITH CHECK ADD FOREIGN KEY([id_utilisateur])
REFERENCES [dbo].[UTILISATEUR] ([id_utilisateur])
GO
ALTER TABLE [dbo].[COMMANDE]  WITH CHECK ADD FOREIGN KEY([id_client])
REFERENCES [dbo].[CLIENT] ([id_client])
GO
ALTER TABLE [dbo].[COMMANDE]  WITH CHECK ADD FOREIGN KEY([id_utilisateur])
REFERENCES [dbo].[UTILISATEUR] ([id_utilisateur])
GO
ALTER TABLE [dbo].[FACTURE]  WITH CHECK ADD FOREIGN KEY([id_client])
REFERENCES [dbo].[CLIENT] ([id_client])
GO
ALTER TABLE [dbo].[FACTURE]  WITH CHECK ADD FOREIGN KEY([id_utilisateur])
REFERENCES [dbo].[UTILISATEUR] ([id_utilisateur])
GO
ALTER TABLE [dbo].[LIGNE_BL]  WITH CHECK ADD FOREIGN KEY([id_bl])
REFERENCES [dbo].[BON_LIVRAISON] ([id_bl])
GO
ALTER TABLE [dbo].[LIGNE_BL]  WITH CHECK ADD FOREIGN KEY([id_ligne_commande])
REFERENCES [dbo].[LIGNE_COMMANDE] ([id_ligne])
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE]  WITH CHECK ADD FOREIGN KEY([id_commande])
REFERENCES [dbo].[COMMANDE] ([id_commande])
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE]  WITH CHECK ADD FOREIGN KEY([id_produit])
REFERENCES [dbo].[PRODUIT] ([id_produit])
GO
ALTER TABLE [dbo].[LIGNE_FACTURE]  WITH CHECK ADD FOREIGN KEY([id_facture])
REFERENCES [dbo].[FACTURE] ([id_facture])
GO
ALTER TABLE [dbo].[LIGNE_FACTURE]  WITH CHECK ADD FOREIGN KEY([id_ligne_bl])
REFERENCES [dbo].[LIGNE_BL] ([id_ligne_bl])
GO
ALTER TABLE [dbo].[REGLEMENT]  WITH CHECK ADD  CONSTRAINT [FK_reglement_facture] FOREIGN KEY([id_facture])
REFERENCES [dbo].[FACTURE] ([id_facture])
GO
ALTER TABLE [dbo].[REGLEMENT] CHECK CONSTRAINT [FK_reglement_facture]
GO
ALTER TABLE [dbo].[REGLEMENT]  WITH CHECK ADD  CONSTRAINT [FK_reglement_utilisateur] FOREIGN KEY([id_utilisateur])
REFERENCES [dbo].[UTILISATEUR] ([id_utilisateur])
GO
ALTER TABLE [dbo].[REGLEMENT] CHECK CONSTRAINT [FK_reglement_utilisateur]
GO
ALTER TABLE [dbo].[BON_LIVRAISON]  WITH CHECK ADD  CONSTRAINT [CK_bl_statut] CHECK  (([statut]='ANNULE' OR [statut]='EMIS'))
GO
ALTER TABLE [dbo].[BON_LIVRAISON] CHECK CONSTRAINT [CK_bl_statut]
GO
ALTER TABLE [dbo].[COMMANDE]  WITH CHECK ADD  CONSTRAINT [CK_commande_statut] CHECK  (([statut]='ANNULEE' OR [statut]='LIVREE' OR [statut]='PARTIELLEMENT_LIVREE' OR [statut]='VALIDEE' OR [statut]='BROUILLON'))
GO
ALTER TABLE [dbo].[COMMANDE] CHECK CONSTRAINT [CK_commande_statut]
GO
ALTER TABLE [dbo].[FACTURE]  WITH CHECK ADD  CONSTRAINT [CK_facture_ht] CHECK  (([montant_ht]>=(0)))
GO
ALTER TABLE [dbo].[FACTURE] CHECK CONSTRAINT [CK_facture_ht]
GO
ALTER TABLE [dbo].[FACTURE]  WITH CHECK ADD  CONSTRAINT [CK_facture_statut] CHECK  (([statut]='ANNULEE' OR [statut]='REGLEE' OR [statut]='PARTIELLEMENT_REGLEE' OR [statut]='NON_REGLEE'))
GO
ALTER TABLE [dbo].[FACTURE] CHECK CONSTRAINT [CK_facture_statut]
GO
ALTER TABLE [dbo].[FACTURE]  WITH CHECK ADD  CONSTRAINT [CK_facture_ttc] CHECK  (([montant_ttc]>=(0)))
GO
ALTER TABLE [dbo].[FACTURE] CHECK CONSTRAINT [CK_facture_ttc]
GO
ALTER TABLE [dbo].[FACTURE]  WITH CHECK ADD  CONSTRAINT [CK_facture_tva] CHECK  (([montant_tva]>=(0)))
GO
ALTER TABLE [dbo].[FACTURE] CHECK CONSTRAINT [CK_facture_tva]
GO
ALTER TABLE [dbo].[LIGNE_BL]  WITH CHECK ADD  CONSTRAINT [CK_lignebl_qte] CHECK  (([quantite_livree]>(0)))
GO
ALTER TABLE [dbo].[LIGNE_BL] CHECK CONSTRAINT [CK_lignebl_qte]
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE]  WITH CHECK ADD  CONSTRAINT [CK_lignecmd_prix] CHECK  (([prix_unitaire_ht]>=(0)))
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE] CHECK CONSTRAINT [CK_lignecmd_prix]
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE]  WITH CHECK ADD  CONSTRAINT [CK_lignecmd_qte] CHECK  (([quantite]>(0)))
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE] CHECK CONSTRAINT [CK_lignecmd_qte]
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE]  WITH CHECK ADD  CONSTRAINT [CK_lignecmd_tva] CHECK  (([taux_tva]>=(0) AND [taux_tva]<=(100)))
GO
ALTER TABLE [dbo].[LIGNE_COMMANDE] CHECK CONSTRAINT [CK_lignecmd_tva]
GO
ALTER TABLE [dbo].[LIGNE_FACTURE]  WITH CHECK ADD  CONSTRAINT [CK_lignefac_prix] CHECK  (([prix_unitaire_ht]>=(0)))
GO
ALTER TABLE [dbo].[LIGNE_FACTURE] CHECK CONSTRAINT [CK_lignefac_prix]
GO
ALTER TABLE [dbo].[LIGNE_FACTURE]  WITH CHECK ADD  CONSTRAINT [CK_lignefac_qte] CHECK  (([quantite_facturee]>(0)))
GO
ALTER TABLE [dbo].[LIGNE_FACTURE] CHECK CONSTRAINT [CK_lignefac_qte]
GO
ALTER TABLE [dbo].[LIGNE_FACTURE]  WITH CHECK ADD  CONSTRAINT [CK_lignefac_tva] CHECK  (([taux_tva]>=(0) AND [taux_tva]<=(100)))
GO
ALTER TABLE [dbo].[LIGNE_FACTURE] CHECK CONSTRAINT [CK_lignefac_tva]
GO
ALTER TABLE [dbo].[PRODUIT]  WITH CHECK ADD  CONSTRAINT [CK_produit_prix] CHECK  (([prix_ht]>=(0)))
GO
ALTER TABLE [dbo].[PRODUIT] CHECK CONSTRAINT [CK_produit_prix]
GO
ALTER TABLE [dbo].[PRODUIT]  WITH CHECK ADD  CONSTRAINT [CK_produit_stock] CHECK  (([quantite_stock]>=(0)))
GO
ALTER TABLE [dbo].[PRODUIT] CHECK CONSTRAINT [CK_produit_stock]
GO
ALTER TABLE [dbo].[PRODUIT]  WITH CHECK ADD  CONSTRAINT [CK_produit_tva] CHECK  (([taux_tva]>=(0) AND [taux_tva]<=(100)))
GO
ALTER TABLE [dbo].[PRODUIT] CHECK CONSTRAINT [CK_produit_tva]
GO
ALTER TABLE [dbo].[REGLEMENT]  WITH CHECK ADD  CONSTRAINT [CK_reglement_mode] CHECK  (([mode_paiement]='CARTE' OR [mode_paiement]='VIREMENT' OR [mode_paiement]='CHEQUE' OR [mode_paiement]='ESPECES'))
GO
ALTER TABLE [dbo].[REGLEMENT] CHECK CONSTRAINT [CK_reglement_mode]
GO
ALTER TABLE [dbo].[REGLEMENT]  WITH CHECK ADD  CONSTRAINT [CK_reglement_montant] CHECK  (([montant]>(0)))
GO
ALTER TABLE [dbo].[REGLEMENT] CHECK CONSTRAINT [CK_reglement_montant]
GO
ALTER TABLE [dbo].[UTILISATEUR]  WITH CHECK ADD  CONSTRAINT [CK_utilisateur_role] CHECK  (([role]='COMPTABLE' OR [role]='MAGASINIER' OR [role]='COMMERCIAL' OR [role]='ADMIN'))
GO
ALTER TABLE [dbo].[UTILISATEUR] CHECK CONSTRAINT [CK_utilisateur_role]
GO
