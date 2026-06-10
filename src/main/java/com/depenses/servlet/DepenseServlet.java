package com.depenses.servlet;

import com.depenses.dao.DepenseDAO.FiltreDepense;
import com.depenses.model.Categorie;
import com.depenses.model.Depense;
import com.depenses.model.Utilisateur;
import com.depenses.service.CategorieService;
import com.depenses.service.DepenseService;
import com.depenses.service.ServiceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/depenses/*")
public class DepenseServlet extends HttpServlet {

    private final DepenseService   depenseService   = new DepenseService();
    private final CategorieService categorieService = new CategorieService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo(); // null | "/nouveau" | "/modifier" | "/supprimer"
        if (path == null || path.equals("/")) {
            lister(req, resp);
        } else if (path.equals("/nouveau")) {
            formulaireAjout(req, resp);
        } else if (path.equals("/modifier")) {
            formulaireModif(req, resp);
        } else if (path.equals("/supprimer")) {
            supprimer(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo();
        if ("/nouveau".equals(path)) {
            enregistrer(req, resp);
        } else if ("/modifier".equals(path)) {
            mettreAJour(req, resp);
        } else {
            resp.sendError(404);
        }
    }

    // ---- Actions ----

    private void lister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur u = utilisateur(req);
        int page   = intParam(req, "page",   1);
        int taille = intParam(req, "taille", 10);

        LocalDate debut = localDate(req, "debut");
        LocalDate fin   = localDate(req, "fin");
        Integer catId   = intParamOrNull(req, "categorieId");
        BigDecimal mMin = bdParam(req, "montantMin");
        BigDecimal mMax = bdParam(req, "montantMax");
        String motCle   = req.getParameter("motCle");
        String tri      = req.getParameter("tri") != null ? req.getParameter("tri") : "date";
        String ordre    = req.getParameter("ordre") != null ? req.getParameter("ordre") : "DESC";

        FiltreDepense filtre = new FiltreDepense(debut, fin, catId, mMin, mMax, motCle, tri, ordre, page, taille);
        try {
            List<Depense> depenses = depenseService.lister(u.getId(), filtre);
            int total              = depenseService.compter(u.getId(), filtre);
            List<Categorie> cats   = categorieService.lister(u.getId());
            int totalPages         = (int) Math.ceil((double) total / taille);

            req.setAttribute("depenses",    depenses);
            req.setAttribute("totalItems",  total);
            req.setAttribute("totalPages",  totalPages);
            req.setAttribute("page",        page);
            req.setAttribute("categories",  cats);
            req.setAttribute("filtre",      filtre);
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/depenses/liste.jsp").forward(req, resp);
    }

    private void formulaireAjout(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        chargerCategories(req);
        req.getRequestDispatcher("/WEB-INF/views/depenses/form.jsp").forward(req, resp);
    }

    private void formulaireModif(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur u = utilisateur(req);
        int id = intParam(req, "id", 0);
        try {
            Depense d = depenseService.trouver(id, u.getId());
            req.setAttribute("depense", d);
            chargerCategories(req);
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/depenses/form.jsp").forward(req, resp);
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur u = utilisateur(req);
        Depense d = lireDuForm(req, u.getId());
        try {
            depenseService.ajouter(d);
            resp.sendRedirect(req.getContextPath() + "/depenses?succes=ajout");
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("depense", d);
            chargerCategories(req);
            req.getRequestDispatcher("/WEB-INF/views/depenses/form.jsp").forward(req, resp);
        }
    }

    private void mettreAJour(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur u = utilisateur(req);
        Depense d = lireDuForm(req, u.getId());
        d.setId(intParam(req, "id", 0));
        try {
            depenseService.modifier(d);
            resp.sendRedirect(req.getContextPath() + "/depenses?succes=modif");
        } catch (ServiceException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("depense", d);
            chargerCategories(req);
            req.getRequestDispatcher("/WEB-INF/views/depenses/form.jsp").forward(req, resp);
        }
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        Utilisateur u = utilisateur(req);
        int id = intParam(req, "id", 0);
        try {
            depenseService.supprimer(id, u.getId());
        } catch (ServiceException ignored) {}
        resp.sendRedirect(req.getContextPath() + "/depenses?succes=suppression");
    }

    // ---- Helpers ----

    private Depense lireDuForm(HttpServletRequest req, int utilisateurId) {
        Depense d = new Depense();
        d.setUtilisateurId(utilisateurId);
        String montantStr = req.getParameter("montant");
        if (montantStr != null && !montantStr.isBlank())
            try { d.setMontant(new BigDecimal(montantStr.replace(",", "."))); } catch (NumberFormatException ignored) {}
        String dateStr = req.getParameter("dateDepense");
        d.setDateDepense(dateStr != null && !dateStr.isBlank() ? LocalDate.parse(dateStr) : LocalDate.now());
        d.setDescription(req.getParameter("description"));
        d.setLieu(req.getParameter("lieu"));
        String mp = req.getParameter("moyenPaiement");
        if (mp != null && !mp.isBlank()) try { d.setMoyenPaiement(Depense.MoyenPaiement.valueOf(mp)); } catch (IllegalArgumentException ignored) {}
        String catStr = req.getParameter("categorieId");
        if (catStr != null && !catStr.isBlank()) try { d.setCategorieId(Integer.parseInt(catStr)); } catch (NumberFormatException ignored) {}
        return d;
    }

    private void chargerCategories(HttpServletRequest req) throws ServletException, IOException {
        Utilisateur u = utilisateur(req);
        try {
            req.setAttribute("categories", categorieService.lister(u.getId()));
        } catch (ServiceException e) {
            req.setAttribute("erreurCat", e.getMessage());
        }
    }

    private Utilisateur utilisateur(HttpServletRequest req) {
        return (Utilisateur) req.getSession().getAttribute("utilisateur");
    }

    private int intParam(HttpServletRequest req, String name, int def) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return def;
        try { return Integer.parseInt(v); } catch (NumberFormatException e) { return def; }
    }

    private Integer intParamOrNull(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try { return Integer.parseInt(v); } catch (NumberFormatException e) { return null; }
    }

    private LocalDate localDate(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try { return LocalDate.parse(v); } catch (Exception e) { return null; }
    }

    private BigDecimal bdParam(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        if (v == null || v.isBlank()) return null;
        try { return new BigDecimal(v.replace(",", ".")); } catch (NumberFormatException e) { return null; }
    }
}
