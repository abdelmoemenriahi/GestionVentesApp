/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.Facture;
import com.isg.gestionventesapp.model.LigneAFacturer;
import com.isg.gestionventesapp.model.LigneFacture;
import com.isg.gestionventesapp.util.DBConnection;
import com.isg.gestionventesapp.util.RegleMetierException;
import static com.isg.gestionventesapp.util.Constantes.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FactureDAO {

    private static final String SELECT_ENTETE =
        "SELECT f.id_facture, f.numero, f.date_facture, "
      + "f.montant_ht, f.montant_tva, f.montant_ttc, "
      + "f.statut, f.id_client, cl.raison_sociale "
      + "FROM FACTURE f "
      + "JOIN CLIENT cl ON cl.id_client = f.id_client ";

    private Facture mapperEntete(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setIdFacture(rs.getInt("id_facture"));
        f.setNumero(rs.getString("numero"));
        f.setDateFacture(rs.getDate("date_facture").toLocalDate());
        f.setMontantHt(rs.getBigDecimal("montant_ht"));
        f.setMontantTva(rs.getBigDecimal("montant_tva"));
        f.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        f.setStatut(rs.getString("statut"));
        f.setIdClient(rs.getInt("id_client"));
        f.setClientNom(rs.getString("raison_sociale"));
        return f;
    }
    
        // Searches invoices. Every criterion is optional:
    // numero (partial match), idClient (> 0), statut (exact match).
    public List<Facture> rechercher(String numero, int idClient, String statut)
            throws SQLException {

        List<Facture> liste = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        // Only fixed text is concatenated here.
        // User values always go through "?" placeholders.
        StringBuilder sql = new StringBuilder(SELECT_ENTETE);
        sql.append("WHERE 1 = 1 ");

        if (numero != null && !numero.isBlank()) {
            sql.append("AND f.numero LIKE ? ");
            params.add("%" + numero.trim() + "%");
        }

        if (idClient > 0) {
            sql.append("AND f.id_client = ? ");
            params.add(idClient);
        }

        if (statut != null && !statut.isBlank()) {
            sql.append("AND f.statut = ? ");
            params.add(statut);
        }

        sql.append("ORDER BY f.id_facture DESC");

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperEntete(rs));
                }
            }
        }
        return liste;
    }
    
        // Invoices that contain at least one line coming from a delivery
    // note of the given order.
    public List<Facture> listerParCommande(int idCommande) throws SQLException {
        List<Facture> liste = new ArrayList<>();

        String sql = SELECT_ENTETE
            + "WHERE f.id_facture IN ("
            + "  SELECT lf.id_facture FROM LIGNE_FACTURE lf "
            + "  JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
            + "  JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
            + "  WHERE b.id_commande = ?) "
            + "ORDER BY f.id_facture DESC";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperEntete(rs));
                }
            }
        }
        return liste;
    }
    // Lists all invoices, newest first.
    public List<Facture> lister() throws SQLException {
        List<Facture> liste = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     SELECT_ENTETE + "ORDER BY f.id_facture DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapperEntete(rs));
            }
        }
        return liste;
    }

    // Lists delivered quantities that have not yet been invoiced.
    // Cancelled invoices do not count as invoiced quantities.
    public List<LigneAFacturer> lignesAFacturer(int idClient) throws SQLException {

        String sql =
            "SELECT lb.id_ligne_bl, b.numero AS numero_bl, b.date_bl, "
          + "p.reference, p.designation, lb.quantite_livree, "
          + "COALESCE(x.quantite_facturee, 0) AS quantite_facturee, "
          + "lc.prix_unitaire_ht, lc.taux_tva "
          + "FROM LIGNE_BL lb "
          + "JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
          + "JOIN COMMANDE c ON c.id_commande = b.id_commande "
          + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
          + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
          + "LEFT JOIN ( "
          + "    SELECT lf.id_ligne_bl, SUM(lf.quantite_facturee) AS quantite_facturee "
          + "    FROM LIGNE_FACTURE lf "
          + "    JOIN FACTURE f ON f.id_facture = lf.id_facture "
          + "    WHERE f.statut <> ? "
          + "    GROUP BY lf.id_ligne_bl "
          + ") x ON x.id_ligne_bl = lb.id_ligne_bl "
          + "WHERE c.id_client = ? AND b.statut = ? "
          + "ORDER BY b.date_bl, lb.id_ligne_bl";

        List<LigneAFacturer> liste = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, FAC_ANNULEE);
            ps.setInt(2, idClient);
            ps.setString(3, BL_EMIS);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneAFacturer l = new LigneAFacturer();

                    l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    l.setNumeroBl(rs.getString("numero_bl"));
                    l.setDateBl(rs.getDate("date_bl").toLocalDate());
                    l.setReference(rs.getString("reference"));
                    l.setDesignation(rs.getString("designation"));
                    l.setQuantiteLivree(rs.getInt("quantite_livree"));
                    l.setQuantiteFacturee(rs.getInt("quantite_facturee"));
                    l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    l.setTauxTva(rs.getBigDecimal("taux_tva"));

                    if (l.getReste() > 0) {
                        liste.add(l);
                    }
                }
            }
        }
        return liste;
    }

    // Creates one invoice from one or several delivered BL lines.
    // Map key = id_ligne_bl; Map value = quantity to invoice now.
    public int creer(int idClient, LocalDate date, int idUtilisateur,
                     Map<Integer, Integer> quantites)
            throws SQLException, RegleMetierException {

        if (date == null) {
            throw new RegleMetierException("Date de facture invalide.");
        }

        if (quantites == null || quantites.isEmpty()) {
            throw new RegleMetierException("Veuillez sélectionner au moins une quantité.");
        }

        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);

            try {
                // Lock the client row to serialize invoice creation for this client.
                boolean clientActif = false;

                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT actif FROM CLIENT WITH (UPDLOCK, HOLDLOCK) "
                      + "WHERE id_client = ?")) {
                    ps.setInt(1, idClient);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new RegleMetierException("Client introuvable.");
                        }
                        clientActif = rs.getBoolean("actif");
                    }
                }

                if (!clientActif) {
                    throw new RegleMetierException("Ce client est désactivé.");
                }

                // Re-read available quantities inside the transaction.
                List<LigneAFacturer> disponibles = lignesAFacturer(cn, idClient);

                Map<Integer, LigneAFacturer> parId = new HashMap<>();
                for (LigneAFacturer l : disponibles) {
                    parId.put(l.getIdLigneBl(), l);
                }

                BigDecimal montantHt = BigDecimal.ZERO;
                BigDecimal montantTva = BigDecimal.ZERO;
                List<LigneFacture> lignes = new ArrayList<>();

                for (Map.Entry<Integer, Integer> entree : quantites.entrySet()) {
                    int idLigneBl = entree.getKey();
                    int q = (entree.getValue() == null) ? 0 : entree.getValue();

                    if (q < 0) {
                        throw new RegleMetierException("Une quantité ne peut pas être négative.");
                    }

                    if (q == 0) {
                        continue;
                    }

                    LigneAFacturer disponible = parId.get(idLigneBl);

                    if (disponible == null) {
                        throw new RegleMetierException(
                            "Une ligne sélectionnée est introuvable ou déjà entièrement facturée.");
                    }

                    if (q > disponible.getReste()) {
                        throw new RegleMetierException(
                            "Quantité supérieure au reste à facturer pour "
                            + disponible.getReference()
                            + " (reste : " + disponible.getReste() + ").");
                    }

                    LigneFacture ligne = new LigneFacture();
                    ligne.setIdLigneBl(idLigneBl);
                    ligne.setNumeroBl(disponible.getNumeroBl());
                    ligne.setReference(disponible.getReference());
                    ligne.setDesignation(disponible.getDesignation());
                    ligne.setQuantiteFacturee(q);
                    ligne.setPrixUnitaireHt(disponible.getPrixUnitaireHt());
                    ligne.setTauxTva(disponible.getTauxTva());

                    montantHt = montantHt.add(ligne.getMontantHt());
                    montantTva = montantTva.add(ligne.getMontantTva());

                    lignes.add(ligne);
                }

                if (lignes.isEmpty()) {
                    throw new RegleMetierException("Aucune quantité à facturer.");
                }

                montantHt = montantHt.setScale(3, RoundingMode.HALF_UP);
                montantTva = montantTva.setScale(3, RoundingMode.HALF_UP);
                BigDecimal montantTtc = montantHt.add(montantTva)
                        .setScale(3, RoundingMode.HALF_UP);

                // Generate the invoice number.
                long seq;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT NEXT VALUE FOR seq_facture");
                     ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    seq = rs.getLong(1);
                }

                String numero = String.format("FAC-%d-%05d", date.getYear(), seq);

                // Insert invoice header.
                int idFacture;

                String sqlFacture =
                    "INSERT INTO FACTURE "
                  + "(numero, date_facture, montant_ht, montant_tva, montant_ttc, "
                  + "statut, id_client, id_utilisateur) "
                  + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement ps = cn.prepareStatement(
                        sqlFacture, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, numero);
                    ps.setDate(2, Date.valueOf(date));
                    ps.setBigDecimal(3, montantHt);
                    ps.setBigDecimal(4, montantTva);
                    ps.setBigDecimal(5, montantTtc);
                    ps.setString(6, FAC_NON_REGLEE);
                    ps.setInt(7, idClient);
                    ps.setInt(8, idUtilisateur);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Impossible de récupérer l'identifiant de la facture.");
                        }
                        idFacture = keys.getInt(1);
                    }
                }

                // Insert invoice lines.
                String sqlLigne =
                    "INSERT INTO LIGNE_FACTURE "
                  + "(id_facture, id_ligne_bl, quantite_facturee, prix_unitaire_ht, taux_tva) "
                  + "VALUES (?, ?, ?, ?, ?)";

                try (PreparedStatement ps = cn.prepareStatement(sqlLigne)) {
                    for (LigneFacture l : lignes) {
                        ps.setInt(1, idFacture);
                        ps.setInt(2, l.getIdLigneBl());
                        ps.setInt(3, l.getQuantiteFacturee());
                        ps.setBigDecimal(4, l.getPrixUnitaireHt());
                        ps.setBigDecimal(5, l.getTauxTva());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                cn.commit();
                return idFacture;

            } catch (RegleMetierException | SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    // Same query as lignesAFacturer, but using the transaction connection.
    private List<LigneAFacturer> lignesAFacturer(Connection cn, int idClient)
            throws SQLException {

        String sql =
            "SELECT lb.id_ligne_bl, b.numero AS numero_bl, b.date_bl, "
          + "p.reference, p.designation, lb.quantite_livree, "
          + "COALESCE(x.quantite_facturee, 0) AS quantite_facturee, "
          + "lc.prix_unitaire_ht, lc.taux_tva "
          + "FROM LIGNE_BL lb "
          + "JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
          + "JOIN COMMANDE c ON c.id_commande = b.id_commande "
          + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
          + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
          + "LEFT JOIN ( "
          + "    SELECT lf.id_ligne_bl, SUM(lf.quantite_facturee) AS quantite_facturee "
          + "    FROM LIGNE_FACTURE lf "
          + "    JOIN FACTURE f ON f.id_facture = lf.id_facture "
          + "    WHERE f.statut <> ? "
          + "    GROUP BY lf.id_ligne_bl "
          + ") x ON x.id_ligne_bl = lb.id_ligne_bl "
          + "WHERE c.id_client = ? AND b.statut = ? "
          + "ORDER BY b.date_bl, lb.id_ligne_bl";

        List<LigneAFacturer> liste = new ArrayList<>();

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, FAC_ANNULEE);
            ps.setInt(2, idClient);
            ps.setString(3, BL_EMIS);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneAFacturer l = new LigneAFacturer();

                    l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    l.setNumeroBl(rs.getString("numero_bl"));
                    l.setDateBl(rs.getDate("date_bl").toLocalDate());
                    l.setReference(rs.getString("reference"));
                    l.setDesignation(rs.getString("designation"));
                    l.setQuantiteLivree(rs.getInt("quantite_livree"));
                    l.setQuantiteFacturee(rs.getInt("quantite_facturee"));
                    l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    l.setTauxTva(rs.getBigDecimal("taux_tva"));

                    if (l.getReste() > 0) {
                        liste.add(l);
                    }
                }
            }
        }
        return liste;
    }

    // Finds one invoice and loads all its lines.
    public Facture trouverParId(int id) throws SQLException {

        try (Connection cn = DBConnection.getConnection()) {
            Facture f = null;

            try (PreparedStatement ps = cn.prepareStatement(
                    SELECT_ENTETE + "WHERE f.id_facture = ?")) {
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        f = mapperEntete(rs);
                    }
                }
            }

            if (f == null) {
                return null;
            }

            String sql =
                "SELECT lf.id_ligne_facture, lf.id_ligne_bl, "
              + "b.numero AS numero_bl, p.reference, p.designation, "
              + "lf.quantite_facturee, lf.prix_unitaire_ht, lf.taux_tva "
              + "FROM LIGNE_FACTURE lf "
              + "JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
              + "JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
              + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
              + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
              + "WHERE lf.id_facture = ? "
              + "ORDER BY lf.id_ligne_facture";

            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneFacture l = new LigneFacture();

                        l.setIdLigneFacture(rs.getInt("id_ligne_facture"));
                        l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                        l.setNumeroBl(rs.getString("numero_bl"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        l.setQuantiteFacturee(rs.getInt("quantite_facturee"));
                        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        l.setTauxTva(rs.getBigDecimal("taux_tva"));

                        f.getLignes().add(l);
                    }
                }
            }

            return f;
        }
    }
        // Cancels an invoice (status change only, nothing is deleted).
    // Refused if the invoice is already cancelled or has payments.
    public void annuler(int idFacture)
            throws SQLException, RegleMetierException {

        try (Connection cn = DBConnection.getConnection()) {

            cn.setAutoCommit(false);

            try {
                // Same lock as ReglementDAO: a payment and a
                // cancellation can never run at the same time.
                String statut;

                String sqlStatut =
                    "SELECT statut FROM FACTURE "
                  + "WITH (UPDLOCK, HOLDLOCK) WHERE id_facture = ?";

                try (PreparedStatement ps = cn.prepareStatement(sqlStatut)) {
                    ps.setInt(1, idFacture);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new RegleMetierException(
                                    "Facture introuvable.");
                        }
                        statut = rs.getString("statut");
                    }
                }

                if (FAC_ANNULEE.equals(statut)) {
                    throw new RegleMetierException(
                            "Cette facture est déjà annulée.");
                }

                String sqlCompte =
                    "SELECT COUNT(*) FROM REGLEMENT WHERE id_facture = ?";

                try (PreparedStatement ps = cn.prepareStatement(sqlCompte)) {
                    ps.setInt(1, idFacture);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new RegleMetierException(
                                    "Impossible d'annuler : cette facture "
                                  + "a déjà des règlements.");
                        }
                    }
                }

                String sqlUpdate =
                    "UPDATE FACTURE SET statut = ? WHERE id_facture = ?";

                try (PreparedStatement ps = cn.prepareStatement(sqlUpdate)) {
                    ps.setString(1, FAC_ANNULEE);
                    ps.setInt(2, idFacture);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (RegleMetierException | SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}

