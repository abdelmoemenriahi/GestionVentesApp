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

public class UtilisateurDAO {

    // Returns the user if email + hash match and the account is active, otherwise null
    public Utilisateur authentifier(String email, String motDePasseHache) throws SQLException {
        String sql = "SELECT id_utilisateur, nom, prenom, email, role, actif "
                   + "FROM UTILISATEUR WHERE email = ? AND mot_de_passe = ? AND actif = 1";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, motDePasseHache);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilisateur u = new Utilisateur();
                    u.setIdUtilisateur(rs.getInt("id_utilisateur"));
                    u.setNom(rs.getString("nom"));
                    u.setPrenom(rs.getString("prenom"));
                    u.setEmail(rs.getString("email"));
                    u.setRole(rs.getString("role"));
                    u.setActif(rs.getBoolean("actif"));
                    return u;
                }
                return null;
            }
        }
    }
}