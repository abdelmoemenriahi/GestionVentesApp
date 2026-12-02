/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.Commande;
import com.isg.gestionventesapp.model.LigneCommande;
import com.isg.gestionventesapp.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    private static final String SELECT_ENTETE =
        "SELECT c.id_commande, c.numero, c.date_commande, c.statut, c.id_client, "
      + "cl.raison_sociale, c.id_utilisateur "
      + "FROM COMMANDE c JOIN CLIENT cl ON cl.id_client = c.id_client ";

    private Commande mapperEntete(ResultSet rs) throws SQLException {
        Commande c = new Commande();
        c.setIdCommande(rs.getInt("id_commande"));
        c.setNumero(rs.getString("numero"));
        c.setDateCommande(rs.getDate("date_commande").toLocalDate());
        c.setStatut(rs.getString("statut"));
        c.setIdClient(rs.getInt("id_client"));
        c.setClientNom(rs.getString("raison_sociale"));
        c.setIdUtilisateur(rs.getInt("id_utilisateur"));
        return c;
    }

    // Creates a DRAFT order and returns its id. The number comes from the sequence.
    public int creer(Commande c) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            long seq;
            try (PreparedStatement ps = cn.prepareStatement("SELECT NEXT VALUE FOR seq_commande");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                seq = rs.getLong(1);
            }
            String numero = String.format("CMD-%d-%05d", c.getDateCommande().getYear(), seq);

            String sql = "INSERT INTO COMMANDE (numero, date_commande, statut, id_client, id_utilisateur) "
                       + "VALUES (?, ?, 'BROUILLON', ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, numero);
                ps.setDate(2, Date.valueOf(c.getDateCommande()));
                ps.setInt(3, c.getIdClient());
                ps.setInt(4, c.getIdUtilisateur());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    return keys.getInt(1);
                }
            }
        }
    }

    // idClient 0 = all clients; date null = all dates; statut null = all statuses
    public List<Commande> rechercher(int idClient, LocalDate date, String statut) throws SQLException {
        String sql = SELECT_ENTETE
                   + "WHERE (? = 0 OR c.id_client = ?) "
                   + "AND (? IS NULL OR c.date_commande = ?) "
                   + "AND (? IS NULL OR c.statut = ?) "
                   + "ORDER BY c.id_commande DESC";
        Date d = (date == null) ? null : Date.valueOf(date);

        List<Commande> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            ps.setInt(2, idClient);
            ps.setDate(3, d);
            ps.setDate(4, d);
            ps.setString(5, statut);
            ps.setString(6, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapperEntete(rs));
            }
        }
        return liste;
    }

    // Order with its lines (null if not found)
    public Commande trouverParId(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            Commande c = null;
            try (PreparedStatement ps = cn.prepareStatement(SELECT_ENTETE + "WHERE c.id_commande = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) c = mapperEntete(rs);
                }
            }
            if (c == null) return null;

            String sql = "SELECT l.id_ligne, l.id_commande, l.id_produit, p.reference, p.designation, "
                       + "l.quantite, l.prix_unitaire_ht, l.taux_tva, "
                       + "COALESCE((SELECT SUM(lb.quantite_livree) FROM LIGNE_BL lb "
                       + "          JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
                       + "          WHERE lb.id_ligne_commande = l.id_ligne AND b.statut = 'EMIS'), 0) AS quantite_livree "
                       + "FROM LIGNE_COMMANDE l JOIN PRODUIT p ON p.id_produit = l.id_produit "
                       + "WHERE l.id_commande = ? ORDER BY l.id_ligne";
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneCommande l = new LigneCommande();
                        l.setIdLigne(rs.getInt("id_ligne"));
                        l.setIdCommande(rs.getInt("id_commande"));
                        l.setIdProduit(rs.getInt("id_produit"));
                        l.setReference(rs.getString("reference"));
                        l.setDesignation(rs.getString("designation"));
                        l.setQuantite(rs.getInt("quantite"));
                        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        l.setTauxTva(rs.getBigDecimal("taux_tva"));
                        l.setQuantiteLivree(rs.getInt("quantite_livree"));
                        c.getLignes().add(l);
                    }
                }
            }
            return c;
        }
    }

    // Adds a line (price and VAT are COPIED from the product now), or increases the quantity
    // if the product is already in the order. Two statements -> one JDBC transaction.
    public boolean ajouterLigne(int idCommande, int idProduit, int quantite) throws SQLException {
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int n;
                String maj = "UPDATE LIGNE_COMMANDE SET quantite = quantite + ? "
                           + "WHERE id_commande = ? AND id_produit = ?";
                try (PreparedStatement ps = cn.prepareStatement(maj)) {
                    ps.setInt(1, quantite);
                    ps.setInt(2, idCommande);
                    ps.setInt(3, idProduit);
                    n = ps.executeUpdate();
                }
                if (n == 0) {
                    String ins = "INSERT INTO LIGNE_COMMANDE (id_commande, id_produit, quantite, prix_unitaire_ht, taux_tva) "
                               + "SELECT ?, id_produit, ?, prix_ht, taux_tva FROM PRODUIT "
                               + "WHERE id_produit = ? AND actif = 1";
                    try (PreparedStatement ps = cn.prepareStatement(ins)) {
                        ps.setInt(1, idCommande);
                        ps.setInt(2, quantite);
                        ps.setInt(3, idProduit);
                        n = ps.executeUpdate();
                    }
                }
                cn.commit();
                return n > 0;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public boolean supprimerLigne(int idLigne, int idCommande) throws SQLException {
        String sql = "DELETE FROM LIGNE_COMMANDE WHERE id_ligne = ? AND id_commande = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idLigne);
            ps.setInt(2, idCommande);
            return ps.executeUpdate() > 0;
        }
    }

    // Changes the status only if the order is still in the expected status (protects against double clicks)
    public boolean changerStatut(int idCommande, String ancien, String nouveau) throws SQLException {
        String sql = "UPDATE COMMANDE SET statut = ? WHERE id_commande = ? AND statut = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nouveau);
            ps.setInt(2, idCommande);
            ps.setString(3, ancien);
            return ps.executeUpdate() > 0;
        }
    }
}