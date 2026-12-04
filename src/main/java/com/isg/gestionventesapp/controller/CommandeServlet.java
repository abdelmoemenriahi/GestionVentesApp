/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.ClientDAO;
import com.isg.gestionventesapp.dao.CommandeDAO;
import com.isg.gestionventesapp.dao.ProduitDAO;
import com.isg.gestionventesapp.model.Client;
import com.isg.gestionventesapp.model.Commande;
import com.isg.gestionventesapp.model.Produit;
import com.isg.gestionventesapp.model.Utilisateur;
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
import java.util.List;

@WebServlet(name = "CommandeServlet", urlPatterns = {"/commandes"})
public class CommandeServlet extends HttpServlet {
    private final com.isg.gestionventesapp.dao.LivraisonDAO livraisonDao = new com.isg.gestionventesapp.dao.LivraisonDAO();
    private final CommandeDAO dao = new CommandeDAO();
    private final ClientDAO clientDao = new ClientDAO();
    private final ProduitDAO produitDao = new ProduitDAO();
    private final com.isg.gestionventesapp.dao.FactureDAO factureDao = new com.isg.gestionventesapp.dao.FactureDAO();

    private static final String VUE_LISTE  = "/WEB-INF/views/commandes/liste.jsp";
    private static final String VUE_FORM   = "/WEB-INF/views/commandes/form.jsp";
    private static final String VUE_DETAIL = "/WEB-INF/views/commandes/detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            if (action.equals("new")) {
                if (!peutModifier(request)) { refuser(request, response); return; }
                afficherFormulaire(request, response, null, LocalDate.now(), null);

            } else if (action.equals("detail")) {
                afficherDetail(request, response, Integer.parseInt(request.getParameter("id")), null);

            } else {   // list with filters
                int idClient = parseIntOuZero(request.getParameter("client"));
                LocalDate date = parseDate(request.getParameter("date"));
                String statut = request.getParameter("statut");
                if (statut != null && statut.isBlank()) statut = null;

                request.setAttribute("commandes", dao.rechercher(idClient, date, statut));
                request.setAttribute("clients", clientDao.lister());
                request.setAttribute("fClient", idClient);
                request.setAttribute("fDate", date);
                request.setAttribute("fStatut", statut);
                request.getRequestDispatcher(VUE_LISTE).forward(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/commandes");
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        // Second line of defence: the filter lets MAGASINIER read orders, but only ADMIN/COMMERCIAL may change them
        if (!peutModifier(request)) { refuser(request, response); return; }

        String action = request.getParameter("action");
        String base = request.getContextPath() + "/commandes";

        try {
            if ("creer".equals(action)) {
                creer(request, response);
                return;
            }

            int id = Integer.parseInt(request.getParameter("id"));
            Commande c = dao.trouverParId(id);
            if (c == null) { response.sendRedirect(base); return; }
            String detail = base + "?action=detail&id=" + id;

            if ("ajouterLigne".equals(action)) {
                if (!c.getStatut().equals(CMD_BROUILLON)) {
                    afficherDetail(request, response, id, "Seule une commande en brouillon peut être modifiée."); return;
                }
                int idProduit, quantite;
                try {
                    idProduit = Integer.parseInt(request.getParameter("idProduit"));
                    quantite = Integer.parseInt(request.getParameter("quantite").trim());
                } catch (NumberFormatException e) {
                    afficherDetail(request, response, id, "Produit ou quantité invalide."); return;
                }
                if (quantite <= 0) {
                    afficherDetail(request, response, id, "La quantité doit être strictement positive."); return;
                }
                if (!dao.ajouterLigne(id, idProduit, quantite)) {
                    afficherDetail(request, response, id, "Produit introuvable ou inactif."); return;
                }
                response.sendRedirect(detail);

            } else if ("supprimerLigne".equals(action)) {
                if (c.getStatut().equals(CMD_BROUILLON)) {
                    dao.supprimerLigne(Integer.parseInt(request.getParameter("idLigne")), id);
                }
                response.sendRedirect(detail);

            } else if ("valider".equals(action)) {
                String erreur = verifierValidation(c);
                if (erreur != null) { afficherDetail(request, response, id, erreur); return; }
                dao.changerStatut(id, CMD_BROUILLON, CMD_VALIDEE);
                response.sendRedirect(detail);

            } else if ("annuler".equals(action)) {
                // Part 2 will also refuse the cancellation once a delivery note exists
                if (c.getStatut().equals(CMD_BROUILLON) || c.getStatut().equals(CMD_VALIDEE)) {
                    dao.changerStatut(id, c.getStatut(), CMD_ANNULEE);
                    response.sendRedirect(detail);
                } else {
                    afficherDetail(request, response, id, "Cette commande ne peut plus être annulée.");
                }
            } else {
                response.sendRedirect(base);
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(base);
        } catch (SQLException e) {
            throw new ServletException("Erreur d'accès à la base de données", e);
        }
    }

    private void creer(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int idClient = parseIntOuZero(request.getParameter("idClient"));
        LocalDate date = parseDate(request.getParameter("date"));

        String erreur = null;
        Client client = (idClient == 0) ? null : clientDao.trouverParId(idClient);
        if (client == null) erreur = "Veuillez choisir un client.";
        else if (!client.isActif()) erreur = "Ce client est désactivé.";
        else if (date == null) erreur = "Date invalide.";

        if (erreur != null) {
            afficherFormulaire(request, response, erreur, date == null ? LocalDate.now() : date, idClient);
            return;
        }
        Commande c = new Commande();
        c.setIdClient(idClient);
        c.setDateCommande(date);
        c.setIdUtilisateur(((Utilisateur) request.getSession().getAttribute("user")).getIdUtilisateur());

        int id = dao.creer(c);
        response.sendRedirect(request.getContextPath() + "/commandes?action=detail&id=" + id);
    }

    // Business rules to validate an order (brief 4.3)
    private String verifierValidation(Commande c) throws SQLException {
        if (!c.getStatut().equals(CMD_BROUILLON)) return "Seule une commande en brouillon peut être validée.";
        if (c.getLignes().isEmpty()) return "Impossible de valider une commande sans ligne.";
        Client client = clientDao.trouverParId(c.getIdClient());
        if (client == null || !client.isActif()) return "Le client de cette commande est désactivé.";
        return null;
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response,
            String erreur, LocalDate date, Integer idClient)
            throws SQLException, ServletException, IOException {
        List<Client> actifs = new ArrayList<>();
        for (Client cl : clientDao.lister()) if (cl.isActif()) actifs.add(cl);   // inactive clients can't be selected
        request.setAttribute("clients", actifs);
        request.setAttribute("erreur", erreur);
        request.setAttribute("dateSaisie", date);
        request.setAttribute("clientSaisi", idClient);
        request.getRequestDispatcher(VUE_FORM).forward(request, response);
    }

    private void afficherDetail(HttpServletRequest request, HttpServletResponse response, int id, String erreur)
            throws SQLException, ServletException, IOException {
        Commande c = dao.trouverParId(id);
        if (c == null) { response.sendRedirect(request.getContextPath() + "/commandes"); return; }
        if (c.getStatut().equals(CMD_BROUILLON)) {
            List<Produit> actifs = new ArrayList<>();
            for (Produit p : produitDao.rechercher(null)) if (p.isActif()) actifs.add(p);
            request.setAttribute("produits", actifs);
        }
        request.setAttribute("commande", c);
        request.setAttribute("erreur", erreur);
        request.setAttribute("livraisons", livraisonDao.listerParCommande(id));
        request.setAttribute("factures", factureDao.listerParCommande(id));
        request.getRequestDispatcher(VUE_DETAIL).forward(request, response);
    }

    private boolean peutModifier(HttpServletRequest request) {
        Utilisateur u = (Utilisateur) request.getSession().getAttribute("user");
        return u != null && (ROLE_ADMIN.equals(u.getRole()) || ROLE_COMMERCIAL.equals(u.getRole()));
    }

    private void refuser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
    }

    private int parseIntOuZero(String s) {
        try { return Integer.parseInt(s); } catch (RuntimeException e) { return 0; }
    }

    private LocalDate parseDate(String s) {
        try { return (s == null || s.isBlank()) ? null : LocalDate.parse(s); }
        catch (DateTimeParseException e) { return null; }
    }
}
