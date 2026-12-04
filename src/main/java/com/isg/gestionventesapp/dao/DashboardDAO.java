/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.DashboardStats;
import com.isg.gestionventesapp.util.DBConnection;
import static com.isg.gestionventesapp.util.Constantes.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public DashboardStats charger(String role) throws SQLException {

        DashboardStats stats = new DashboardStats();

        boolean admin = ROLE_ADMIN.equals(role);
        boolean commercial = ROLE_COMMERCIAL.equals(role);
        boolean magasinier = ROLE_MAGASINIER.equals(role);
        boolean comptable = ROLE_COMPTABLE.equals(role);

        try (Connection cn = DBConnection.getConnection()) {

            // Clients
            if (admin || commercial) {
                stats.setClientsActifs(
                    compter(cn,
                        "SELECT COUNT(*) FROM CLIENT WHERE actif = 1")
                );
            }

            // Products
            if (admin || commercial || magasinier) {
                stats.setProduitsActifs(
                    compter(cn,
                        "SELECT COUNT(*) FROM PRODUIT WHERE actif = 1")
                );
            }

            // Low stock: threshold = 5 units
            if (admin || magasinier) {
                stats.setProduitsStockFaible(
                    compter(cn,
                        "SELECT COUNT(*) FROM PRODUIT "
                      + "WHERE actif = 1 AND quantite_stock <= 5")
                );
            }

            // Orders
            if (admin || commercial || magasinier) {

                stats.setCommandesTotal(
                    compter(cn,
                        "SELECT COUNT(*) FROM COMMANDE")
                );

                stats.setCommandesEnCours(
                    compter(cn,
                        "SELECT COUNT(*) FROM COMMANDE "
                      + "WHERE statut IN ('" + CMD_BROUILLON + "', '"
                      + CMD_VALIDEE + "', '"
                      + CMD_PARTIELLEMENT_LIVREE + "')")
                );
            }

            // Issued delivery notes
            if (admin || magasinier) {
                stats.setLivraisonsEmises(
                    compter(cn,
                        "SELECT COUNT(*) FROM BON_LIVRAISON "
                      + "WHERE statut = '" + BL_EMIS + "'")
                );
            }

            // Financial indicators
            if (admin || comptable) {

                stats.setFacturesEnAttente(
                    compter(cn,
                        "SELECT COUNT(*) FROM FACTURE "
                      + "WHERE statut IN ('" + FAC_NON_REGLEE + "', '"
                      + FAC_PARTIELLEMENT_REGLEE + "')")
                );

                stats.setTotalFacture(
                    montant(cn,
                        "SELECT COALESCE(SUM(montant_ttc), 0) FROM FACTURE "
                      + "WHERE statut <> '" + FAC_ANNULEE + "'")
                );

                stats.setTotalEncaisse(
                    montant(cn,
                        "SELECT COALESCE(SUM(r.montant), 0) "
                      + "FROM REGLEMENT r "
                      + "JOIN FACTURE f ON f.id_facture = r.id_facture "
                      + "WHERE f.statut <> '" + FAC_ANNULEE + "'")
                );

                String sqlReste =
                    "SELECT COALESCE(SUM("
                  + "f.montant_ttc - COALESCE(p.total_paye, 0)"
                  + "), 0) "
                  + "FROM FACTURE f "
                  + "LEFT JOIN ("
                  + "    SELECT id_facture, SUM(montant) AS total_paye "
                  + "    FROM REGLEMENT "
                  + "    GROUP BY id_facture"
                  + ") p ON p.id_facture = f.id_facture "
                  + "WHERE f.statut <> '" + FAC_ANNULEE + "'";

                stats.setResteAEncaisser(montant(cn, sqlReste));
            }
        }

        return stats;
    }

    private int compter(Connection cn, String sql)
            throws SQLException {

        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    private BigDecimal montant(Connection cn, String sql)
            throws SQLException {

        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal valeur = rs.getBigDecimal(1);
                return valeur != null ? valeur : BigDecimal.ZERO;
            }
        }

        return BigDecimal.ZERO;
    }
}