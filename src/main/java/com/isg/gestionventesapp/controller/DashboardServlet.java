package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.DashboardDAO;
import com.isg.gestionventesapp.model.DashboardStats;
import com.isg.gestionventesapp.model.Utilisateur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Utilisateur user = (Utilisateur) request.getSession()
                .getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            DashboardStats stats =
                    dashboardDAO.charger(user.getRole());

            request.setAttribute("stats", stats);

            request.getRequestDispatcher(
                    "/WEB-INF/views/dashboard/dashboard.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Erreur lors du chargement du tableau de bord.", e);
        }
    }
}