/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.Utilisateur;
import com.isg.gestionventesapp.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private static final String COLONNES =
        "SELECT id_utilisateur, nom, prenom, email, role, actif FROM UTILISATEUR ";

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setIdUtilisateur(rs.getInt("id_utilisateur"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setRole(rs.getString("role"));
        u.setActif(rs.getBoolean("actif"));
        return u;
    }

    // Returns the user if email + hash match and the account is active, otherwise null
    public Utilisateur authentifier(String email, String motDePasseHache) throws SQLException {
        String sql = COLONNES + "WHERE email = ? AND mot_de_passe = ? AND actif = 1";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, motDePasseHache);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    // All accounts, sorted by name
    public List<Utilisateur> lister() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(COLONNES + "ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapper(rs));
            }
        }
        return liste;
    }

    public Utilisateur trouverParId(int id) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(COLONNES + "WHERE id_utilisateur = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    // Creates an active account. The password arrives already hashed.
    // Throws SQLException (error 2601 / 2627) if the email already exists.
    public int ajouter(Utilisateur u, String motDePasseHache) throws SQLException {
        String sql = "INSERT INTO UTILISATEUR (nom, prenom, email, mot_de_passe, role, actif) "
                   + "VALUES (?, ?, ?, ?, ?, 1)";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, motDePasseHache);
            ps.setString(5, u.getRole());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // Updates name, email and role (not the password, not the active flag)
    public boolean modifier(Utilisateur u) throws SQLException {
        String sql = "UPDATE UTILISATEUR SET nom = ?, prenom = ?, email = ?, role = ? "
                   + "WHERE id_utilisateur = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getRole());
            ps.setInt(5, u.getIdUtilisateur());
            return ps.executeUpdate() == 1;
        }
    }

    // Activates or deactivates an account (accounts are never deleted)
    public boolean changerActif(int id, boolean actif) throws SQLException {
        String sql = "UPDATE UTILISATEUR SET actif = ? WHERE id_utilisateur = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    // Replaces the password (already hashed)
    public boolean changerMotDePasse(int id, String motDePasseHache) throws SQLException {
        String sql = "UPDATE UTILISATEUR SET mot_de_passe = ? WHERE id_utilisateur = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, motDePasseHache);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }
}