/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.ProduitDAO;
import com.isg.gestionventesapp.model.Produit;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "ProduitServlet", urlPatterns = {"/produits"})
public class ProduitServlet extends HttpServlet {

    private final ProduitDAO dao = new ProduitDAO();
    private static final String VUE_LISTE = "/WEB-INF/views/produits/liste.jsp";
    private static final String VUE_FORM  = "/WEB-INF/views/produits/form.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            if (action.equals("new")) {
                request.setAttribute("produit", new Produit());
                request.getRequestDispatcher(VUE_FORM).forward(request, response);

            } else if (action.equals("edit")) {
                Produit p = dao.trouverParId(Integer.parseInt(request.getParameter("id")));
                if (p == null) {
                    response.sendRedirect(request.getContextPath() + "/produits");
                    return;
                }
                request.setAttribute("produit", p);
                request.getRequestDispatcher(VUE_FORM).forward(request, response);

            } else {
                String q = request.getParameter("q");
                request.setAttribute("produits", dao.rechercher(q));
                request.setAttribute("q", q);
                request.getRequestDispatcher(VUE_LISTE).forward(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/produits");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("toggle".equals(action)) {
                dao.changerActif(Integer.parseInt(request.getParameter("id")),
                                 "1".equals(request.getParameter("actif")));
                response.sendRedirect(request.getContextPath() + "/produits");
                return;
            }

            // action = save
            Produit p = new Produit();
            List<String> erreurs = new ArrayList<>();

            String idParam = request.getParameter("id");
            p.setIdProduit((idParam == null || idParam.isBlank()) ? 0 : Integer.parseInt(idParam));
            p.setReference(trim(request.getParameter("reference")));
            p.setDesignation(trim(request.getParameter("designation")));

            // Numbers: a bad value is reported as an error, never as an exception
            try {
                p.setPrixHt(new BigDecimal(request.getParameter("prixHt").trim().replace(',', '.')));
                if (p.getPrixHt().signum() < 0) erreurs.add("Le prix HT ne peut pas être négatif.");
            } catch (RuntimeException e) {
                erreurs.add("Prix HT invalide.");
            }
            try {
                p.setTauxTva(new BigDecimal(request.getParameter("tauxTva").trim().replace(',', '.')));
                if (p.getTauxTva().signum() < 0 || p.getTauxTva().compareTo(new BigDecimal("100")) > 0) {
                    erreurs.add("Le taux de TVA doit être compris entre 0 et 100.");
                }
            } catch (RuntimeException e) {
                erreurs.add("Taux de TVA invalide.");
            }
            try {
                p.setQuantiteStock(Integer.parseInt(request.getParameter("quantiteStock").trim()));
                if (p.getQuantiteStock() < 0) erreurs.add("La quantité en stock ne peut pas être négative.");
            } catch (RuntimeException e) {
                erreurs.add("Quantité en stock invalide (entier attendu).");
            }

            if (p.getReference() == null || p.getReference().isEmpty()) {
                erreurs.add("La référence est obligatoire.");
            }
            if (p.getDesignation() == null || p.getDesignation().isEmpty()) {
                erreurs.add("La désignation est obligatoire.");
            }

            if (erreurs.isEmpty()) {
                try {
                    if (p.getIdProduit() == 0) dao.ajouter(p); else dao.modifier(p);
                    response.sendRedirect(request.getContextPath() + "/produits");
                    return;
                } catch (SQLException e) {
                    if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                        erreurs.add("Cette référence existe déjà.");
                    } else {
                        throw e;
                    }
                }
            }
            request.setAttribute("erreurs", erreurs);
            request.setAttribute("produit", p);
            request.getRequestDispatcher(VUE_FORM).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/produits");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    private String trim(String s) { return s == null ? null : s.trim(); }
}
