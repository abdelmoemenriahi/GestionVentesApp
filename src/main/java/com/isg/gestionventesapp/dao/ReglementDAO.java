/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.isg.gestionventesapp.dao;

import com.isg.gestionventesapp.model.Reglement;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReglementDAO {

    private static final List<String> MODES_PAIEMENT =
            Arrays.asList("ESPECES", "CHEQUE", "VIREMENT", "CARTE");

    // Returns payment history for one invoice.
    public List<Reglement> listerParFacture(int idFacture)
            throws SQLException {

        List<Reglement> liste = new ArrayList<>();

        String sql =
            "SELECT r.id_reglement, r.date_reglement, r.montant, "
          + "r.mode_paiement, r.reference, r.observation, "
          + "r.id_facture, r.id_utilisateur, f.numero "
          + "FROM REGLEMENT r "
          + "JOIN FACTURE f ON f.id_facture = r.id_facture "
          + "WHERE r.id_facture = ? "
          + "ORDER BY r.date_reglement DESC, r.id_reglement DESC";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idFacture);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reglement r = new Reglement();

                    r.setIdReglement(rs.getInt("id_reglement"));
                    r.setDateReglement(
                            rs.getDate("date_reglement").toLocalDate());
                    r.setMontant(rs.getBigDecimal("montant"));
                    r.setModePaiement(rs.getString("mode_paiement"));
                    r.setReference(rs.getString("reference"));
                    r.setObservation(rs.getString("observation"));
                    r.setIdFacture(rs.getInt("id_facture"));
                    r.setIdUtilisateur(rs.getInt("id_utilisateur"));
                    r.setNumeroFacture(rs.getString("numero"));

                    liste.add(r);
                }
            }
        }

        return liste;
    }

    // Returns the total amount already paid for one invoice.
    public BigDecimal totalRegle(int idFacture) throws SQLException {

        String sql =
            "SELECT COALESCE(SUM(montant), 0) AS total "
          + "FROM REGLEMENT WHERE id_facture = ?";

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idFacture);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }

        return BigDecimal.ZERO;
    }

    // Registers a payment and updates the invoice status.
    // Returns the generated payment ID.
    public int enregistrer(Reglement reglement)
            throws SQLException, RegleMetierException {

        if (reglement == null) {
            throw new RegleMetierException("Règlement invalide.");
        }

        if (reglement.getDateReglement() == null) {
            throw new RegleMetierException(
                    "Veuillez saisir la date du règlement.");
        }

        if (reglement.getMontant() == null
                || reglement.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegleMetierException(
                    "Le montant doit être strictement positif.");
        }

        if (reglement.getMontant().scale() > 3
                && reglement.getMontant().stripTrailingZeros().scale() > 3) {
            throw new RegleMetierException(
                    "Le montant ne peut pas avoir plus de trois décimales.");
        }

        if (reglement.getIdFacture() <= 0) {
            throw new RegleMetierException("Facture invalide.");
        }

        if (reglement.getIdUtilisateur() <= 0) {
            throw new RegleMetierException("Utilisateur invalide.");
        }

        String mode = reglement.getModePaiement();

        if (mode == null || !MODES_PAIEMENT.contains(mode)) {
            throw new RegleMetierException(
                    "Veuillez sélectionner un mode de paiement valide.");
        }
        if (reglement.getReference() != null
                && reglement.getReference().length() > 100) {
            throw new RegleMetierException(
                    "La référence ne peut pas dépasser 100 caractères.");
        }

        if (reglement.getObservation() != null
                && reglement.getObservation().length() > 500) {
            throw new RegleMetierException(
                    "L'observation ne peut pas dépasser 500 caractères.");
        }

        BigDecimal montant = reglement.getMontant()
                .setScale(3, RoundingMode.HALF_UP);

        try (Connection cn = DBConnection.getConnection()) {

            cn.setAutoCommit(false);

            try {
                BigDecimal montantTtc;
                String statutFacture;

                // Lock the invoice row to prevent concurrent overpayments.
                String sqlFacture =
                    "SELECT montant_ttc, statut "
                  + "FROM FACTURE WITH (UPDLOCK, HOLDLOCK) "
                  + "WHERE id_facture = ?";

                try (PreparedStatement ps =
                        cn.prepareStatement(sqlFacture)) {

                    ps.setInt(1, reglement.getIdFacture());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new RegleMetierException(
                                    "Facture introuvable.");
                        }

                        montantTtc = rs.getBigDecimal("montant_ttc");
                        statutFacture = rs.getString("statut");
                    }
                }

                if (FAC_ANNULEE.equals(statutFacture)) {
                    throw new RegleMetierException(
                            "Impossible de régler une facture annulée.");
                }

                if (FAC_REGLEE.equals(statutFacture)) {
                    throw new RegleMetierException(
                            "Cette facture est déjà entièrement réglée.");
                }

                // Calculate previous payments inside the same transaction.
                BigDecimal dejaRegle;

                String sqlTotal =
                    "SELECT COALESCE(SUM(montant), 0) AS total "
                  + "FROM REGLEMENT WHERE id_facture = ?";

                try (PreparedStatement ps =
                        cn.prepareStatement(sqlTotal)) {

                    ps.setInt(1, reglement.getIdFacture());

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        dejaRegle = rs.getBigDecimal("total");
                    }
                }

                BigDecimal reste = montantTtc.subtract(dejaRegle);

                if (reste.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RegleMetierException(
                            "Cette facture ne possède aucun montant restant.");
                }

                if (montant.compareTo(reste) > 0) {
                    throw new RegleMetierException(
                            "Le montant dépasse le reste à payer : "
                            + reste.setScale(3, RoundingMode.HALF_UP)
                            + ".");
                }

                // Insert the payment.
                String sqlInsert =
                    "INSERT INTO REGLEMENT "
                  + "(date_reglement, montant, mode_paiement, "
                  + "reference, observation, id_facture, id_utilisateur) "
                  + "VALUES (?, ?, ?, ?, ?, ?, ?)";

                int idReglement;

                try (PreparedStatement ps = cn.prepareStatement(
                        sqlInsert, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setDate(1,
                            Date.valueOf(reglement.getDateReglement()));
                    ps.setBigDecimal(2, montant);
                    ps.setString(3, mode);
                    ps.setString(4, reglement.getReference());
                    ps.setString(5, reglement.getObservation());
                    ps.setInt(6, reglement.getIdFacture());
                    ps.setInt(7, reglement.getIdUtilisateur());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Impossible de récupérer l'identifiant du règlement.");
                        }

                        idReglement = keys.getInt(1);
                    }
                }

                // Calculate the new total and update invoice status.
                BigDecimal nouveauTotal = dejaRegle.add(montant);

                String nouveauStatut;

                if (nouveauTotal.compareTo(montantTtc) >= 0) {
                    nouveauStatut = FAC_REGLEE;
                } else {
                    nouveauStatut = FAC_PARTIELLEMENT_REGLEE;
                }

                String sqlUpdate =
                    "UPDATE FACTURE SET statut = ? WHERE id_facture = ?";

                try (PreparedStatement ps =
                        cn.prepareStatement(sqlUpdate)) {

                    ps.setString(1, nouveauStatut);
                    ps.setInt(2, reglement.getIdFacture());
                    ps.executeUpdate();
                }

                cn.commit();

                return idReglement;

            } catch (RegleMetierException | SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}

