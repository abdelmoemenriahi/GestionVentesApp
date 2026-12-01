package com.isg.gestionventesapp.filter;

import com.isg.gestionventesapp.model.Utilisateur;
import static com.isg.gestionventesapp.util.Constantes.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter extends HttpFilter {

    // URL prefix -> roles allowed. A prefix not listed here only needs a login.
    private static final Map<String, Set<String>> ACCES = Map.of(
        "/admin",      Set.of(ROLE_ADMIN),
        "/clients",    Set.of(ROLE_ADMIN, ROLE_COMMERCIAL),
        "/produits",   Set.of(ROLE_ADMIN, ROLE_COMMERCIAL, ROLE_MAGASINIER),
        "/commandes",  Set.of(ROLE_ADMIN, ROLE_COMMERCIAL, ROLE_MAGASINIER),
        "/livraisons", Set.of(ROLE_ADMIN, ROLE_MAGASINIER),
        "/factures",   Set.of(ROLE_ADMIN, ROLE_COMPTABLE),
        "/reglements", Set.of(ROLE_ADMIN, ROLE_COMPTABLE)
    );

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {

        String path = request.getServletPath();

        // 1. Public paths
        if (path.equals("/login") || path.startsWith("/css/")) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Must be logged in
        HttpSession session = request.getSession(false);
        Utilisateur user = (session == null) ? null : (Utilisateur) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // 3. Must have the right role for this module (first segment of the path)
        String[] parts = path.split("/");
        String prefixe = parts.length > 1 ? "/" + parts[1] : "/";
        Set<String> rolesAutorises = ACCES.get(prefixe);

        if (rolesAutorises != null && !rolesAutorises.contains(user.getRole())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);   // HTTP 403
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        chain.doFilter(request, response);
    }
}