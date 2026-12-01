package com.isg.gestionventesapp.controller;

import com.isg.gestionventesapp.dao.UtilisateurDAO;
import com.isg.gestionventesapp.model.Utilisateur;
import com.isg.gestionventesapp.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    // GET /login -> just show the form
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
               .forward(request, response);
    }
    // POST /login -> the form was submitted, check the credentials
@Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    String email = request.getParameter("email");
    String password = request.getParameter("password");

    try {
        Utilisateur u = new UtilisateurDAO()
                .authentifier(email, PasswordUtil.hash(password));
        if (u != null) {
            request.getSession().setAttribute("user", u);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            request.setAttribute("erreur", "Email ou mot de passe incorrect");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                   .forward(request, response);
        }
    } catch (SQLException e) {
        throw new ServletException("Erreur d'accès à la base de données", e);
    }   
}
}