/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Filter.java to edit this template
 */
package com.isg.gestionventesapp.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {

        String path = request.getServletPath();

        // Public paths: the login page itself and static files
        boolean publicPath = path.equals("/login") || path.startsWith("/css/");

        HttpSession session = request.getSession(false);
        boolean connecte = session != null && session.getAttribute("user") != null;

        if (publicPath || connecte) {
            chain.doFilter(request, response);   // let the request continue
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
