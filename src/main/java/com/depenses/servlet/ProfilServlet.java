package com.depenses.servlet;

import com.depenses.model.Utilisateur;
import com.depenses.service.AuthService;
import com.depenses.service.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/profil")
public class ProfilServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/profil.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
        String action = req.getParameter("action");

        try {
            if ("profil".equals(action)) {
                String nom    = req.getParameter("nomAffichage");
                String devise = req.getParameter("devise");
                authService.mettreAJourProfil(u.getId(), nom, devise);
                u.setNomAffichage(nom);
                u.setDevise(devise);
                req.getSession().setAttribute("utilisateur", u);
                req.setAttribute("succes", "Profil mis à jour.");
            } else if ("mdp".equals(action)) {
                String ancien  = req.getParameter("ancienMdp");
                String nouveau = req.getParameter("nouveauMdp");
                String confirm = req.getParameter("confirmMdp");
                if (!nouveau.equals(confirm))
                    throw new ServiceException("Les mots de passe ne correspondent pas.");
                // Vérifier ancien MDP
                authService.connecter(u.getEmail(), ancien);
                authService.reinitialiserMotDePasse(u.getId(), nouveau);
                req.setAttribute("succes", "Mot de passe modifié.");
            }
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/profil.jsp").forward(req, resp);
    }
}
