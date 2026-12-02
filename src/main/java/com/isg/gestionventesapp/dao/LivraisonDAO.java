/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.BonLivraison;
import com.isg.gestionventesapp.model.LigneALivrer;
import com.isg.gestionventesapp.model.LigneBl;
import com.isg.gestionventesapp.util.DBConnection;
import com.isg.gestionventesapp.util.RegleMetierException;
import static com.isg.gestionventesapp.util.Constantes.*;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LivraisonDAO {

    // Delivered quantity only counts BL with status EMIS
    private static final String SQL_LIGNES_A_LIVRER =
        "SELECT l.id_ligne, l.id_produit, p.reference, p.designation, l.quantite, p.quantite_stock, "
      + "COALESCE((SELECT SUM(lb.quantite_livree) FROM LIGNE_BL lb "
      + "          JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
      + "          WHERE lb.id_ligne_commande = l.id_ligne AND b.statut = 'EMIS'), 0) AS livre "
      + "FROM LIGNE_COMMANDE l JOIN PRODUIT p ON p.id_produit = l.id_produit "
      + "WHERE l.id_commande = ? ORDER BY l.id_ligne";

    public List<LigneALivrer> lignesALivrer(int idCommande) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            return lignesALivrer(cn, idCommande);
        }
    }

    // Same query on an existing connection (used inside the transaction)
    private List<LigneALivrer> lignesALivrer(Connection cn, int idCommande) throws SQLException {
        List<LigneALivrer> liste = new ArrayList<>();
        try (PreparedStatement ps = cn.prepareStatement(SQL_LIGNES_A_LIVRER)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneALivrer l = new LigneALivrer();
                    l.setIdLigneCommande(rs.getInt("id_ligne"));
                    l.setIdProduit(rs.getInt("id_produit"));
                    l.setReference(rs.getString("reference"));
                    l.setDesignation(rs.getString("designation"));
                    l.setQuantiteCommandee(rs.getInt("quantite"));
                    l.setQuantiteLivree(rs.getInt("livre"));
                    l.setStock(rs.getInt("quantite_stock"));
                    liste.add(l);
                }
            }
        }
        return liste;
    }

    /**
     * Creates a BL in ONE transaction: header, lines, stock decrease, order status.
     * quantites: id of the order line -> quantity delivered now (missing or 0 = nothing).
     * Any broken rule -> RegleMetierException and rollback: nothing is saved.
     */
    public int creer(int idCommande, LocalDate date, int idUtilisateur, Map<Integer, Integer> quantites)
            throws SQLException, RegleMetierException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                // 1. Lock the order row: two BL for the same order cannot run at the same time
                String statut;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT statut FROM COMMANDE WITH (UPDLOCK, ROWLOCK) WHERE id_commande = ?")) {
                    ps.setInt(1, idCommande);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new RegleMetierException("Commande introuvable.");
                        statut = rs.getString("statut");
                    }
                }
                if (!statut.equals(CMD_VALIDEE) && !statut.equals(CMD_PARTIELLEMENT_LIVREE)) {
                    throw new RegleMetierException("Cette commande n'est pas livrable (statut : " + statut + ").");
                }

                // 2. Check every quantity against what remains to deliver
                List<LigneALivrer> lignes = lignesALivrer(cn, idCommande);
                boolean auMoinsUne = false;
                boolean toutLivre = true;
                for (LigneALivrer l : lignes) {
                    int q = quantites.getOrDefault(l.getIdLigneCommande(), 0);
                    if (q < 0) {
                        throw new RegleMetierException("Quantité négative pour " + l.getReference() + ".");
                    }
                    if (q > l.getReste()) {
                        throw new RegleMetierException("Quantité supérieure au reste à livrer pour "
                                + l.getReference() + " (reste : " + l.getReste() + ").");
                    }
                    if (q > 0) auMoinsUne = true;
                    if (q < l.getReste()) toutLivre = false;
                }
                if (!auMoinsUne) throw new RegleMetierException("Aucune quantité à livrer.");

                // 3. BL header (number from the sequence)
                long seq;
                try (PreparedStatement ps = cn.prepareStatement("SELECT NEXT VALUE FOR seq_bl");
                     ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    seq = rs.getLong(1);
                }
                String numero = String.format("BL-%d-%05d", date.getYear(), seq);
                int idBl;
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO BON_LIVRAISON (numero, date_bl, statut, id_commande, id_utilisateur) "
                      + "VALUES (?, ?, 'EMIS', ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, numero);
                    ps.setDate(2, Date.valueOf(date));
                    ps.setInt(3, idCommande);
                    ps.setInt(4, idUtilisateur);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idBl = keys.getInt(1);
                    }
                }

                // 4. Lines + stock decrease (the WHERE refuses to go below zero)
                for (LigneALivrer l : lignes) {
                    int q = quantites.getOrDefault(l.getIdLigneCommande(), 0);
                    if (q == 0) continue;

                    try (PreparedStatement ps = cn.prepareStatement(
                            "INSERT INTO LIGNE_BL (id_bl, id_ligne_commande, quantite_livree) VALUES (?, ?, ?)")) {
                        ps.setInt(1, idBl);
                        ps.setInt(2, l.getIdLigneCommande());
                        ps.setInt(3, q);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = cn.prepareStatement(
                            "UPDATE PRODUIT SET quantite_stock = quantite_stock - ? "
                          + "WHERE id_produit = ? AND quantite_stock >= ?")) {
                        ps.setInt(1, q);
                        ps.setInt(2, l.getIdProduit());
                        ps.setInt(3, q);
                        if (ps.executeUpdate() == 0) {
                            throw new RegleMetierException("Stock insuffisant pour " + l.getReference()
                                    + " (stock : " + l.getStock() + ").");
                        }
                    }
                }

                // 5. Order status
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE COMMANDE SET statut = ? WHERE id_commande = ?")) {
                    ps.setString(1, toutLivre ? CMD_LIVREE : CMD_PARTIELLEMENT_LIVREE);
                    ps.setInt(2, idCommande);
                    ps.executeUpdate();
                }

                cn.commit();
                return idBl;

            } catch (RegleMetierException | SQLException e) {
                cn.rollback();   // everything done since setAutoCommit(false) is cancelled
                throw e;
            }
        }
    }

    private static final String SELECT_ENTETE =
        "SELECT b.id_bl, b.numero, b.date_bl, b.statut, b.id_commande, "
      + "c.numero AS numero_commande, cl.raison_sociale "
      + "FROM BON_LIVRAISON b "
      + "JOIN COMMANDE c ON c.id_commande = b.id_commande "
      + "JOIN CLIENT cl ON cl.id_client = c.id_client ";

    private BonLivraison mapperEntete(ResultSet rs) throws SQLException {
        BonLivraison b = new BonLivraison();
        b.setIdBl(rs.getInt("id_bl"));
        b.setNumero(rs.getString("numero"));
        b.setDateBl(rs.getDate("date_bl").toLocalDate());
        b.setStatut(rs.getString("statut"));
        b.setIdCommande(rs.getInt("id_commande"));
        b.setNumeroCommande(rs.getString("numero_commande"));
        b.setClientNom(rs.getString("raison_sociale"));
        return b;
    }

    public List<BonLivraison> lister() throws SQLException {
        List<BonLivraison> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_ENTETE + "ORDER BY b.id_bl DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapperEntete(rs));
        }
        return liste;
    }

    public List<BonLivraison> listerParCommande(int idCommande) throws SQLException {
        List<BonLivraison> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_ENTETE + "WHERE b.id_commande = ? ORDER BY b.id_bl")) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapperEntete(rs));
            }
        }
        return liste;
    }

    public BonLivraison trouverParId(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            BonLivraison b = null;
            try (PreparedStatement ps = cn.prepareStatement(SELECT_ENTETE + "WHERE b.id_bl = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) b = mapperEntete(rs);
                }
            }
            if (b == null) return null;

            String sql = "SELECT lb.id_ligne_bl, lb.id_bl, lb.id_ligne_commande, p.reference, p.designation, "
                       + "lb.quantite_livree "
                       + "FROM LIGNE_BL lb "
                       + "JOIN LIGNE_COMMANDE l ON l.id_ligne = lb.id_ligne_commande "
                       + "JOIN PRODUIT p ON p.id_produit = l.id_produit "
                       + "WHERE lb.id_bl = ? ORDER BY lb.id_ligne_bl";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneBl l = new LigneBl();
                        l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                        l.setIdBl(rs.getInt("id_bl"));
                        l.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        l.setQuantiteLivree(rs.getInt("quantite_livree"));
                        b.getLignes().add(l);
                    }
                }
            }
            return b;
        }
    }
}
