    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.ClientDAO;
import com.isg.gestionventesapp.model.Client;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "ClientServlet", urlPatterns = {"/clients"})
public class ClientServlet extends HttpServlet {

    private final ClientDAO dao = new ClientDAO();
    private final com.isg.gestionventesapp.dao.CommandeDAO commandeDao = new com.isg.gestionventesapp.dao.CommandeDAO();
    private final com.isg.gestionventesapp.dao.FactureDAO factureDao = new com.isg.gestionventesapp.dao.FactureDAO();
    private static final String VUE_HISTORIQUE = "/WEB-INF/views/clients/historique.jsp";

    private static final String VUE_LISTE = "/WEB-INF/views/clients/liste.jsp";
    private static final String VUE_FORM  = "/WEB-INF/views/clients/form.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            if (action.equals("new")) {
                request.setAttribute("client", new Client());
                request.getRequestDispatcher(VUE_FORM).forward(request, response);

            } else if (action.equals("edit")) {
                Client c = dao.trouverParId(Integer.parseInt(request.getParameter("id")));
                if (c == null) {
                    response.sendRedirect(request.getContextPath() + "/clients");
                    return;
                }
                request.setAttribute("client", c);
                request.getRequestDispatcher(VUE_FORM).forward(request, response);
            
            }else if (action.equals("historique")) {
                int id = Integer.parseInt(request.getParameter("id"));
                Client c = dao.trouverParId(id);
                if (c == null) {
                    response.sendRedirect(request.getContextPath() + "/clients");
                    return;
                }
                request.setAttribute("client", c);
                request.setAttribute("commandes", commandeDao.rechercher(id, null, null));
                request.setAttribute("factures", factureDao.rechercher(null, id, null));
                request.getRequestDispatcher(VUE_HISTORIQUE).forward(request, response);

            }
            else {   // list, with optional search
                String q = request.getParameter("q");
                request.setAttribute("clients", dao.rechercher(q));
                request.setAttribute("q", q);
                request.getRequestDispatcher(VUE_LISTE).forward(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/clients");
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
                int id = Integer.parseInt(request.getParameter("id"));
                boolean actif = "1".equals(request.getParameter("actif"));
                dao.changerActif(id, actif);
                response.sendRedirect(request.getContextPath() + "/clients");
                return;
            }

            // action = save (insert if id = 0, otherwise update)
            Client c = new Client();
            String idParam = request.getParameter("id");
            c.setIdClient((idParam == null || idParam.isBlank()) ? 0 : Integer.parseInt(idParam));
            c.setRaisonSociale(trim(request.getParameter("raisonSociale")));
            c.setAdresse(videEnNull(request.getParameter("adresse")));
            c.setTelephone(videEnNull(request.getParameter("telephone")));
            c.setEmail(videEnNull(request.getParameter("email")));
            c.setIdentifiantFiscal(videEnNull(request.getParameter("identifiantFiscal")));

            List<String> erreurs = valider(c);
            if (erreurs.isEmpty()) {
                try {
                    if (c.getIdClient() == 0) dao.ajouter(c); else dao.modifier(c);
                    response.sendRedirect(request.getContextPath() + "/clients");   // Post/Redirect/Get
                    return;
                } catch (SQLException e) {
                    // 2601 / 2627 = unique index violation (duplicate tax ID)
                    if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                        erreurs.add("Cet identifiant fiscal est déjà utilisé par un autre client.");
                    } else {
                        throw e;
                    }
                }
            }
            // errors: back to the form, keeping what the user typed
            request.setAttribute("erreurs", erreurs);
            request.setAttribute("client", c);
            request.getRequestDispatcher(VUE_FORM).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/clients");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    private List<String> valider(Client c) {
        List<String> erreurs = new ArrayList<>();
        if (c.getRaisonSociale() == null || c.getRaisonSociale().isEmpty()) {
            erreurs.add("La raison sociale (ou le nom) est obligatoire.");
        }
        if (c.getEmail() != null && !c.getEmail().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            erreurs.add("Format d'email invalide.");
        }
        if (c.getTelephone() != null && !c.getTelephone().matches("^[0-9+ ().-]{6,20}$")) {
            erreurs.add("Format de téléphone invalide.");
        }
        return erreurs;
    }

    private String trim(String s) { return s == null ? null : s.trim(); }

    // Optional fields: empty string becomes null (stored as NULL in the database)
    private String videEnNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}