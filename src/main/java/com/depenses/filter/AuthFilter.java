package com.depenses.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebFilter(urlPatterns = "/*", filterName = "AuthFilter")
public class AuthFilter implements Filter {

    private static final String[] PUBLIQUES = {
        "/auth/login", "/auth/register", "/auth/mot-de-passe-oublie",
        "/css/", "/js/", "/favicon.ico"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Encodage UTF-8
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI().substring(req.getContextPath().length());

        // Toujours laisser passer les ressources publiques
        for (String pub : PUBLIQUES) {
            if (uri.startsWith(pub)) {
                chain.doFilter(request, response);
                return;
            }
        }

        HttpSession session = req.getSession(false);
        boolean connecte = session != null && session.getAttribute("utilisateur") != null;

        if (connecte) {
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
        }
    }
}
