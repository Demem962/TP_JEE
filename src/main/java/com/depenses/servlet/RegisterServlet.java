package com.depenses.servlet;

import com.depenses.service.AuthService;
import com.depenses.service.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/auth/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String nom        = req.getParameter("nomAffichage");
        String email      = req.getParameter("email");
        String mdp        = req.getParameter("motDePasse");
        String mdpConfirm = req.getParameter("motDePasseConfirm");

        if (mdp == null || !mdp.equals(mdpConfirm)) {
            req.setAttribute("erreur", "Les mots de passe ne correspondent pas.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }
        if (mdp.length() < 6) {
            req.setAttribute("erreur", "Le mot de passe doit contenir au moins 6 caractères.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
            return;
        }

        try {
            authService.inscrire(nom, email, mdp);
            resp.sendRedirect(req.getContextPath() + "/auth/login?inscrit=1");
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        }
    }
}
