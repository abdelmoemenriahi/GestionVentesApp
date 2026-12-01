/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.Produit;
import com.isg.gestionventesapp.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    private static final String COLONNES =
        "id_produit, reference, designation, prix_ht, taux_tva, quantite_stock, actif";

    private Produit mapper(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setIdProduit(rs.getInt("id_produit"));
        p.setReference(rs.getString("reference"));
        p.setDesignation(rs.getString("designation"));
        p.setPrixHt(rs.getBigDecimal("prix_ht"));
        p.setTauxTva(rs.getBigDecimal("taux_tva"));
        p.setQuantiteStock(rs.getInt("quantite_stock"));
        p.setActif(rs.getBoolean("actif"));
        return p;
    }

    // Search by reference or designation; null/empty = all products
    public List<Produit> rechercher(String motCle) throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM PRODUIT "
                   + "WHERE (? IS NULL OR reference LIKE ? OR designation LIKE ?) "
                   + "ORDER BY reference";
        String mot = (motCle == null || motCle.isBlank()) ? null : motCle.trim();
        String like = (mot == null) ? null : "%" + mot + "%";

        List<Produit> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, mot);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        }
        return liste;
    }

    public Produit trouverParId(int id) throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM PRODUIT WHERE id_produit = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public boolean ajouter(Produit p) throws SQLException {
        String sql = "INSERT INTO PRODUIT (reference, designation, prix_ht, taux_tva, quantite_stock) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getDesignation());
            ps.setBigDecimal(3, p.getPrixHt());
            ps.setBigDecimal(4, p.getTauxTva());
            ps.setInt(5, p.getQuantiteStock());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean modifier(Produit p) throws SQLException {
        String sql = "UPDATE PRODUIT SET reference = ?, designation = ?, prix_ht = ?, "
                   + "taux_tva = ?, quantite_stock = ? WHERE id_produit = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getDesignation());
            ps.setBigDecimal(3, p.getPrixHt());
            ps.setBigDecimal(4, p.getTauxTva());
            ps.setInt(5, p.getQuantiteStock());
            ps.setInt(6, p.getIdProduit());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean changerActif(int id, boolean actif) throws SQLException {
        String sql = "UPDATE PRODUIT SET actif = ? WHERE id_produit = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}