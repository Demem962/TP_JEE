package com.depenses.servlet;

import com.depenses.model.Utilisateur;
import com.depenses.service.CategorieService;
import com.depenses.service.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/categories/*")
public class CategorieServlet extends HttpServlet {

    private final CategorieService service = new CategorieService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur u = utilisateur(req);
        try {
            req.setAttribute("categories", service.lister(u.getId()));
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/categories/liste.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String path = req.getPathInfo();
        Utilisateur u = utilisateur(req);

        try {
            if ("/ajouter".equals(path)) {
                service.ajouter(req.getParameter("nom"), u.getId());
            } else if ("/renommer".equals(path)) {
                int id = Integer.parseInt(req.getParameter("id"));
                service.renommer(id, u.getId(), req.getParameter("nouveauNom"));
            } else if ("/supprimer".equals(path)) {
                int id = Integer.parseInt(req.getParameter("id"));
                String rStr = req.getParameter("reclasserVersId");
                Integer reclasserId = (rStr != null && !rStr.isBlank()) ? Integer.parseInt(rStr) : null;
                service.supprimer(id, u.getId(), reclasserId);
            }
            resp.sendRedirect(req.getContextPath() + "/categories?succes=1");
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
            try { req.setAttribute("categories", service.lister(u.getId())); } catch (ServiceException ignored) {}
            req.getRequestDispatcher("/WEB-INF/views/categories/liste.jsp").forward(req, resp);
        }
    }

    private Utilisateur utilisateur(HttpServletRequest req) {
        return (Utilisateur) req.getSession().getAttribute("utilisateur");
    }
}
