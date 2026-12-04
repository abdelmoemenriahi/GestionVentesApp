/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.UtilisateurDAO;
import com.isg.gestionventesapp.model.Utilisateur;
import com.isg.gestionventesapp.util.PasswordUtil;
import static com.isg.gestionventesapp.util.Constantes.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Account management. Only ADMIN reaches /admin/* (see AuthFilter).
@WebServlet(name = "AdminUtilisateurServlet", urlPatterns = {"/admin/utilisateurs"})
public class AdminUtilisateurServlet extends HttpServlet {

    private final UtilisateurDAO dao = new UtilisateurDAO();

    private static final String VUE_LISTE = "/WEB-INF/views/admin/utilisateurs.jsp";
    private static final String VUE_FORM  = "/WEB-INF/views/admin/utilisateur-form.jsp";

    private static final List<String> ROLES =
            List.of(ROLE_ADMIN, ROLE_COMMERCIAL, ROLE_MAGASINIER, ROLE_COMPTABLE);

    private static final int MDP_MIN = 6;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            if (action.equals("new")) {
                afficherFormulaire(request, response, new Utilisateur(), new ArrayList<>());

            } else if (action.equals("edit")) {
                Utilisateur u = dao.trouverParId(Integer.parseInt(request.getParameter("id")));
                if (u == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/utilisateurs");
                    return;
                }
                afficherFormulaire(request, response, u, new ArrayList<>());

            } else {
                afficherListe(request, response, null);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/utilisateurs");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        Utilisateur moi = (Utilisateur) request.getSession().getAttribute("user");
        String action = request.getParameter("action");
        String retour = request.getContextPath() + "/admin/utilisateurs";

        try {
            // Activate / deactivate an account
            if ("toggle".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                boolean actif = "1".equals(request.getParameter("actif"));

                if (id == moi.getIdUtilisateur() && !actif) {
                    afficherListe(request, response,
                            "Vous ne pouvez pas désactiver votre propre compte.");
                    return;
                }
                dao.changerActif(id, actif);
                response.sendRedirect(retour);
                return;
            }

            // Reset a password
            if ("password".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                String mdp = request.getParameter("motDePasse");
                Utilisateur u = dao.trouverParId(id);

                if (u == null) {
                    response.sendRedirect(retour);
                    return;
                }
                if (mdp == null || mdp.length() < MDP_MIN) {
                    List<String> erreurs = new ArrayList<>();
                    erreurs.add("Le mot de passe doit contenir au moins " + MDP_MIN + " caractères.");
                    afficherFormulaire(request, response, u, erreurs);
                    return;
                }
                dao.changerMotDePasse(id, PasswordUtil.hash(mdp));
                response.sendRedirect(retour);
                return;
            }

            // action = save (insert if id = 0, otherwise update)
            Utilisateur u = new Utilisateur();
            String idParam = request.getParameter("id");
            u.setIdUtilisateur((idParam == null || idParam.isBlank()) ? 0 : Integer.parseInt(idParam));
            u.setNom(trim(request.getParameter("nom")));
            u.setPrenom(trim(request.getParameter("prenom")));
            u.setEmail(trim(request.getParameter("email")));
            u.setRole(request.getParameter("role"));
            String mdp = request.getParameter("motDePasse");

            List<String> erreurs = valider(u, mdp);

            // An admin cannot change his own role (he could lock himself out)
            if (u.getIdUtilisateur() != 0
                    && u.getIdUtilisateur() == moi.getIdUtilisateur()
                    && !moi.getRole().equals(u.getRole())) {
                erreurs.add("Vous ne pouvez pas modifier votre propre rôle.");
            }

            if (erreurs.isEmpty()) {
                try {
                    if (u.getIdUtilisateur() == 0) {
                        dao.ajouter(u, PasswordUtil.hash(mdp));
                    } else {
                        dao.modifier(u);
                        if (u.getIdUtilisateur() == moi.getIdUtilisateur()) {
                            // keep the session in sync with the database
                            moi.setNom(u.getNom());
                            moi.setPrenom(u.getPrenom());
                            moi.setEmail(u.getEmail());
                        }
                    }
                    response.sendRedirect(retour);   // Post/Redirect/Get
                    return;
                } catch (SQLException e) {
                    // 2601 / 2627 = unique constraint violation (duplicate email)
                    if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                        erreurs.add("Cet email est déjà utilisé par un autre compte.");
                    } else {
                        throw e;
                    }
                }
            }
            afficherFormulaire(request, response, u, erreurs);

        } catch (NumberFormatException e) {
            response.sendRedirect(retour);
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    private List<String> valider(Utilisateur u, String mdp) {
        List<String> erreurs = new ArrayList<>();

        if (u.getNom() == null || u.getNom().isEmpty()) {
            erreurs.add("Le nom est obligatoire.");
        } else if (u.getNom().length() > 100) {
            erreurs.add("Le nom ne peut pas dépasser 100 caractères.");
        }

        if (u.getPrenom() == null || u.getPrenom().isEmpty()) {
            erreurs.add("Le prénom est obligatoire.");
        } else if (u.getPrenom().length() > 100) {
            erreurs.add("Le prénom ne peut pas dépasser 100 caractères.");
        }

        if (u.getEmail() == null || u.getEmail().isEmpty()) {
            erreurs.add("L'email est obligatoire.");
        } else if (u.getEmail().length() > 150
                || !u.getEmail().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            erreurs.add("Format d'email invalide.");
        }

        if (u.getRole() == null || !ROLES.contains(u.getRole())) {
            erreurs.add("Veuillez choisir un rôle valide.");
        }

        // The password is only typed when the account is created
        if (u.getIdUtilisateur() == 0 && (mdp == null || mdp.length() < MDP_MIN)) {
            erreurs.add("Le mot de passe doit contenir au moins " + MDP_MIN + " caractères.");
        }
        return erreurs;
    }

    private void afficherListe(HttpServletRequest request, HttpServletResponse response,
            String erreur) throws SQLException, ServletException, IOException {
        request.setAttribute("utilisateurs", dao.lister());
        request.setAttribute("erreur", erreur);
        request.getRequestDispatcher(VUE_LISTE).forward(request, response);
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response,
            Utilisateur u, List<String> erreurs) throws ServletException, IOException {
        request.setAttribute("utilisateur", u);
        request.setAttribute("roles", ROLES);
        request.setAttribute("erreurs", erreurs);
        request.getRequestDispatcher(VUE_FORM).forward(request, response);
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
