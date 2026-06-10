package com.depenses.servlet;

import com.depenses.model.Utilisateur;
import com.depenses.service.DepenseService;
import com.depenses.service.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DepenseService depenseService = new DepenseService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");

        // Période : mois courant par défaut
        LocalDate debut = LocalDate.now().withDayOfMonth(1);
        LocalDate fin   = LocalDate.now();

        String pDebut = req.getParameter("debut");
        String pFin   = req.getParameter("fin");
        if (pDebut != null && !pDebut.isBlank()) debut = LocalDate.parse(pDebut);
        if (pFin   != null && !pFin.isBlank())   fin   = LocalDate.parse(pFin);

        try {
            BigDecimal total           = depenseService.totalPeriode(u.getId(), debut, fin);
            Map<String, BigDecimal> parCat = depenseService.totalParCategorie(u.getId(), debut, fin);
            Map<String, BigDecimal> evo    = depenseService.evolutionMensuelle(u.getId());

            req.setAttribute("total",    total);
            req.setAttribute("parCat",   parCat);
            req.setAttribute("evolution",evo);
            req.setAttribute("debut",    debut);
            req.setAttribute("fin",      fin);

        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
        }

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
