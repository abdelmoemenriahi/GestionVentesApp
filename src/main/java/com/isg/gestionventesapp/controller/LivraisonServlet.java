/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.CommandeDAO;
import com.isg.gestionventesapp.dao.LivraisonDAO;
import com.isg.gestionventesapp.model.Commande;
import com.isg.gestionventesapp.model.LigneALivrer;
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

// The AuthFilter already restricts /livraisons to ADMIN and MAGASINIER
@WebServlet(name = "LivraisonServlet", urlPatterns = {"/livraisons"})
public class LivraisonServlet extends HttpServlet {

    private final LivraisonDAO dao = new LivraisonDAO();
    private final CommandeDAO commandeDao = new CommandeDAO();

    private static final String VUE_LISTE  = "/WEB-INF/views/livraisons/liste.jsp";
    private static final String VUE_FORM   = "/WEB-INF/views/livraisons/form.jsp";
    private static final String VUE_DETAIL = "/WEB-INF/views/livraisons/detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            if (action.equals("new")) {
                int idCommande = Integer.parseInt(request.getParameter("idCommande"));
                afficherFormulaire(request, response, idCommande, null, LocalDate.now(), new HashMap<>());

            } else if (action.equals("detail")) {
                var bl = dao.trouverParId(Integer.parseInt(request.getParameter("id")));
                if (bl == null) { response.sendRedirect(request.getContextPath() + "/livraisons"); return; }
                request.setAttribute("bl", bl);
                request.getRequestDispatcher(VUE_DETAIL).forward(request, response);

            } else {   // list + orders waiting to be prepared
                List<Commande> aPreparer = new ArrayList<>();
                aPreparer.addAll(commandeDao.rechercher(0, null, CMD_VALIDEE));
                aPreparer.addAll(commandeDao.rechercher(0, null, CMD_PARTIELLEMENT_LIVREE));
                request.setAttribute("aPreparer", aPreparer);
                request.setAttribute("livraisons", dao.lister());
                request.getRequestDispatcher(VUE_LISTE).forward(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/livraisons");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try {
            int idCommande = Integer.parseInt(request.getParameter("idCommande"));
            LocalDate date = parseDate(request.getParameter("date"));
            if (date == null) date = LocalDate.now();

            // Read one quantity per order line: the inputs are named qte_<idLigneCommande>
            Map<Integer, Integer> quantites = new HashMap<>();
            Map<Integer, String> saisies = new HashMap<>();   // to refill the form after an error
            String erreurSaisie = null;
            for (LigneALivrer l : dao.lignesALivrer(idCommande)) {
                String brut = request.getParameter("qte_" + l.getIdLigneCommande());
                saisies.put(l.getIdLigneCommande(), brut == null ? "" : brut);
                if (brut == null || brut.isBlank()) continue;
                try {
                    quantites.put(l.getIdLigneCommande(), Integer.parseInt(brut.trim()));
                } catch (NumberFormatException e) {
                    erreurSaisie = "Quantité invalide pour " + l.getReference() + " (entier attendu).";
                }
            }
            if (erreurSaisie != null) {
                afficherFormulaire(request, response, idCommande, erreurSaisie, date, saisies);
                return;
            }

            int idUtilisateur = ((Utilisateur) request.getSession().getAttribute("user")).getIdUtilisateur();
            try {
                int idBl = dao.creer(idCommande, date, idUtilisateur, quantites);
                response.sendRedirect(request.getContextPath() + "/livraisons?action=detail&id=" + idBl);
            } catch (RegleMetierException e) {
                afficherFormulaire(request, response, idCommande, e.getMessage(), date, saisies);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/livraisons");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response,
            int idCommande, String erreur, LocalDate date, Map<Integer, String> saisies)
            throws SQLException, ServletException, IOException {
        Commande c = commandeDao.trouverParId(idCommande);
        if (c == null) { response.sendRedirect(request.getContextPath() + "/livraisons"); return; }
        request.setAttribute("commande", c);
        request.setAttribute("lignes", dao.lignesALivrer(idCommande));
        request.setAttribute("erreur", erreur);
        request.setAttribute("dateSaisie", date);
        request.setAttribute("saisies", saisies);
        request.getRequestDispatcher(VUE_FORM).forward(request, response);
    }

    private LocalDate parseDate(String s) {
        try { return (s == null || s.isBlank()) ? null : LocalDate.parse(s); }
        catch (DateTimeParseException e) { return null; }
    }
}