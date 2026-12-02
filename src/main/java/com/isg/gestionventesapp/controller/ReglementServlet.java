/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.FactureDAO;
import com.isg.gestionventesapp.dao.ReglementDAO;
import com.isg.gestionventesapp.model.Facture;
import com.isg.gestionventesapp.model.Reglement;
import com.isg.gestionventesapp.model.Utilisateur;
import com.isg.gestionventesapp.util.RegleMetierException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "ReglementServlet", urlPatterns = {"/reglements"})
public class ReglementServlet extends HttpServlet {

    private final FactureDAO factureDao = new FactureDAO();
    private final ReglementDAO reglementDao = new ReglementDAO();

    private static final String VUE_LISTE =
            "/WEB-INF/views/reglements/liste.jsp";

    private static final String VUE_DETAIL =
            "/WEB-INF/views/reglements/detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        try {
            if ("detail".equals(action)) {

                int idFacture = parseIntOuZero(
                        request.getParameter("id"));

                if (idFacture <= 0) {
                    response.sendRedirect(
                            request.getContextPath() + "/reglements");
                    return;
                }

                afficherDetail(request, response, idFacture, null);

            } else {
                afficherListe(request, response);
            }

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur lors de l'accès aux règlements.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        int idFacture = parseIntOuZero(
                request.getParameter("idFacture"));

        if (idFacture <= 0) {
            response.sendRedirect(
                    request.getContextPath() + "/reglements");
            return;
        }

        try {
            Utilisateur user = (Utilisateur) request.getSession()
                    .getAttribute("user");

            if (user == null) {
                response.sendRedirect(
                        request.getContextPath() + "/login");
                return;
            }

            Reglement reglement = new Reglement();

            reglement.setIdFacture(idFacture);
            reglement.setIdUtilisateur(user.getIdUtilisateur());

            LocalDate date = parseDate(
                    request.getParameter("dateReglement"));

            reglement.setDateReglement(date);

            String montantSaisi = request.getParameter("montant");

            try {
                if (montantSaisi == null || montantSaisi.isBlank()) {
                    throw new NumberFormatException();
                }

                reglement.setMontant(
                        new BigDecimal(montantSaisi.trim().replace(',', '.')));

            } catch (NumberFormatException e) {
                afficherDetail(request, response, idFacture,
                        "Montant invalide. Veuillez saisir un nombre valide.");
                return;
            }

            reglement.setModePaiement(
                    request.getParameter("modePaiement"));

            reglement.setReference(
                    valeurOuNull(request.getParameter("reference")));

            reglement.setObservation(
                    valeurOuNull(request.getParameter("observation")));

            try {
                reglementDao.enregistrer(reglement);

                response.sendRedirect(
                        request.getContextPath()
                        + "/reglements?action=detail&id=" + idFacture);

            } catch (RegleMetierException e) {
                afficherDetail(request, response,
                        idFacture, e.getMessage());
            }

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur lors de l'enregistrement du règlement.", e);
        }
    }

    private void afficherListe(HttpServletRequest request,
            HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        java.util.List<Facture> factures = factureDao.lister();

        Map<Integer, BigDecimal> montantsRegles = new HashMap<>();
        Map<Integer, BigDecimal> restesAPayer = new HashMap<>();

        for (Facture facture : factures) {

            BigDecimal totalRegle =
                    reglementDao.totalRegle(facture.getIdFacture());

            BigDecimal reste = facture.getMontantTtc()
                    .subtract(totalRegle);

            if (reste.compareTo(BigDecimal.ZERO) < 0) {
                reste = BigDecimal.ZERO;
            }

            montantsRegles.put(facture.getIdFacture(), totalRegle);
            restesAPayer.put(facture.getIdFacture(), reste);
        }

        request.setAttribute("factures", factures);
        request.setAttribute("montantsRegles", montantsRegles);
        request.setAttribute("restesAPayer", restesAPayer);

        request.getRequestDispatcher(VUE_LISTE)
                .forward(request, response);
    }

    private void afficherDetail(HttpServletRequest request,
            HttpServletResponse response, int idFacture, String erreur)
            throws SQLException, ServletException, IOException {

        Facture facture = factureDao.trouverParId(idFacture);

        if (facture == null) {
            response.sendRedirect(
                    request.getContextPath() + "/reglements");
            return;
        }

        BigDecimal totalRegle =
                reglementDao.totalRegle(idFacture);

        BigDecimal reste = facture.getMontantTtc()
                .subtract(totalRegle);

        if (reste.compareTo(BigDecimal.ZERO) < 0) {
            reste = BigDecimal.ZERO;
        }

        request.setAttribute("facture", facture);
        request.setAttribute("reglements",
                reglementDao.listerParFacture(idFacture));
        request.setAttribute("totalRegle", totalRegle);
        request.setAttribute("resteAPayer", reste);
        request.setAttribute("erreur", erreur);

        // Preserve submitted values when validation fails.
        if (request.getAttribute("dateSaisie") == null) {
            request.setAttribute("dateSaisie", LocalDate.now());
        }

        request.getRequestDispatcher(VUE_DETAIL)
                .forward(request, response);
    }

    private int parseIntOuZero(String valeur) {
        try {
            return Integer.parseInt(valeur);
        } catch (RuntimeException e) {
            return 0;
        }
    }

    private LocalDate parseDate(String valeur) {
        try {
            return (valeur == null || valeur.isBlank())
                    ? null : LocalDate.parse(valeur);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String valeurOuNull(String valeur) {
        return (valeur == null || valeur.isBlank())
                ? null : valeur.trim();
    }
}
