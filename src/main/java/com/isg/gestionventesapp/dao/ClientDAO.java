/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.Client;
import com.isg.gestionventesapp.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    private static final String COLONNES =
        "id_client, raison_sociale, adresse, telephone, email, identifiant_fiscal, actif";

    // Builds a Client from the current row of the ResultSet
    private Client mapper(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setRaisonSociale(rs.getString("raison_sociale"));
        c.setAdresse(rs.getString("adresse"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        c.setActif(rs.getBoolean("actif"));
        return c;
    }

    public List<Client> lister() throws SQLException {
        return rechercher(null);
    }

    // motCle null or empty = all clients
    public List<Client> rechercher(String motCle) throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM CLIENT "
                   + "WHERE (? IS NULL OR raison_sociale LIKE ? OR email LIKE ? OR identifiant_fiscal LIKE ?) "
                   + "ORDER BY raison_sociale";
        String mot = (motCle == null || motCle.isBlank()) ? null : motCle.trim();
        String like = (mot == null) ? null : "%" + mot + "%";

        List<Client> liste = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, mot);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapper(rs));
                }
            }
        }
        return liste;
    }

    public Client trouverParId(int id) throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM CLIENT WHERE id_client = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    public boolean ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO CLIENT (raison_sociale, adresse, telephone, email, identifiant_fiscal) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean modifier(Client c) throws SQLException {
        String sql = "UPDATE CLIENT SET raison_sociale = ?, adresse = ?, telephone = ?, "
                   + "email = ?, identifiant_fiscal = ? WHERE id_client = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            ps.setInt(6, c.getIdClient());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean changerActif(int id, boolean actif) throws SQLException {
        String sql = "UPDATE CLIENT SET actif = ? WHERE id_client = ?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}
