/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.ClientDAO;
import com.isg.gestionventesapp.dao.FactureDAO;
import com.isg.gestionventesapp.model.Client;
import com.isg.gestionventesapp.model.Facture;
import com.isg.gestionventesapp.model.LigneAFacturer;
import com.isg.gestionventesapp.model.Utilisateur;
import com.isg.gestionventesapp.util.RegleMetierException;
import static com.isg.gestionventesapp.util.Constantes.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "FactureServlet", urlPatterns = {"/factures"})
public class FactureServlet extends HttpServlet {

    private final FactureDAO dao = new FactureDAO();
    private final ClientDAO clientDao = new ClientDAO();

    private static final String VUE_LISTE =
            "/WEB-INF/views/factures/liste.jsp";
    private static final String VUE_FORM =
            "/WEB-INF/views/factures/form.jsp";
    private static final String VUE_DETAIL =
            "/WEB-INF/views/factures/detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            if ("new".equals(action)) {
                int idClient = parseIntOuZero(request.getParameter("client"));
                afficherFormulaire(request, response, idClient, null,
                        LocalDate.now(), new HashMap<>());

            } else if ("detail".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Facture f = dao.trouverParId(id);

                if (f == null) {
                    response.sendRedirect(request.getContextPath() + "/factures");
                    return;
                }

                request.setAttribute("facture", f);
                request.getRequestDispatcher(VUE_DETAIL).forward(request, response);

            } else {
                String numero = request.getParameter("numero");
                int clientFiltre = parseIntOuZero(request.getParameter("client"));
                String statutFiltre = request.getParameter("statut");

                request.setAttribute("factures",
                        dao.rechercher(numero, clientFiltre, statutFiltre));
                request.setAttribute("clients", clientDao.lister());
                request.setAttribute("numeroSaisi", numero);
                request.setAttribute("clientFiltre", clientFiltre);
                request.setAttribute("statutFiltre", statutFiltre);

                request.getRequestDispatcher(VUE_LISTE).forward(request, response);
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/factures");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        if ("annuler".equals(request.getParameter("action"))) {
            annulerFacture(request, response);
            return;
        }

        try {
            int idClient = parseIntOuZero(request.getParameter("idClient"));
            LocalDate date = parseDate(request.getParameter("date"));

            Map<Integer, Integer> quantites = new HashMap<>();
            Map<Integer, String> saisies = new HashMap<>();
            String erreurSaisie = null;

            // Read the submitted quantities.
            List<LigneAFacturer> disponibles = dao.lignesAFacturer(idClient);

            for (LigneAFacturer l : disponibles) {
                String brut = request.getParameter("qte_" + l.getIdLigneBl());

                saisies.put(l.getIdLigneBl(), brut == null ? "" : brut);

                if (brut == null || brut.isBlank()) continue;

                try {
                    quantites.put(l.getIdLigneBl(), Integer.parseInt(brut.trim()));
                } catch (NumberFormatException e) {
                    erreurSaisie = "Quantité invalide pour " + l.getReference()
                            + " (un entier est attendu).";
                }
            }

            if (erreurSaisie != null) {
                afficherFormulaire(request, response, idClient, erreurSaisie,
                        date == null ? LocalDate.now() : date, saisies);
                return;
            }

            if (date == null) {
                afficherFormulaire(request, response, idClient,
                        "Date de facture invalide.", LocalDate.now(), saisies);
                return;
            }

            Utilisateur user =
                    (Utilisateur) request.getSession().getAttribute("user");

            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            try {
                int idFacture = dao.creer(
                        idClient, date, user.getIdUtilisateur(), quantites);

                response.sendRedirect(request.getContextPath()
                        + "/factures?action=detail&id=" + idFacture);

            } catch (RegleMetierException e) {
                afficherFormulaire(request, response, idClient,
                        e.getMessage(), date, saisies);
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/factures");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }
        private void annulerFacture(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        int id = parseIntOuZero(request.getParameter("id"));

        if (id <= 0) {
            response.sendRedirect(request.getContextPath() + "/factures");
            return;
        }

        try {
            try {
                dao.annuler(id);
                response.sendRedirect(request.getContextPath()
                        + "/factures?action=detail&id=" + id);

            } catch (RegleMetierException e) {
                Facture f = dao.trouverParId(id);

                if (f == null) {
                    response.sendRedirect(
                            request.getContextPath() + "/factures");
                    return;
                }

                request.setAttribute("facture", f);
                request.setAttribute("erreur", e.getMessage());
                request.getRequestDispatcher(VUE_DETAIL)
                        .forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur d'accès à la base de données", e);
        }
    }

    private void afficherFormulaire(HttpServletRequest request,
            HttpServletResponse response, int idClient, String erreur,
            LocalDate date, Map<Integer, String> saisies)
            throws SQLException, ServletException, IOException {

        List<Client> clientsActifs = new ArrayList<>();

        for (Client c : clientDao.lister()) {
            if (c.isActif()) {
                clientsActifs.add(c);
            }
        }

        request.setAttribute("clients", clientsActifs);
        request.setAttribute("clientSaisi", idClient);
        request.setAttribute("dateSaisie", date);
        request.setAttribute("erreur", erreur);
        request.setAttribute("saisies", saisies);

        List<LigneAFacturer> lignes = new ArrayList<>();

        if (idClient > 0) {
            Client client = clientDao.trouverParId(idClient);

            if (client != null && client.isActif()) {
                lignes = dao.lignesAFacturer(idClient);
            }
        }

        request.setAttribute("lignes", lignes);
        request.getRequestDispatcher(VUE_FORM).forward(request, response);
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
}
