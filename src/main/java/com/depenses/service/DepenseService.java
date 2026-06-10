package com.depenses.service;

import com.depenses.dao.CategorieDAO;
import com.depenses.dao.DepenseDAO;
import com.depenses.dao.DepenseDAO.FiltreDepense;
import com.depenses.model.Depense;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DepenseService {

    private final DepenseDAO   depenseDAO   = new DepenseDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();

    public Depense ajouter(Depense d) throws ServiceException {
        valider(d);
        try {
            return depenseDAO.creer(d);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'ajout de la dépense.", e);
        }
    }

    public void modifier(Depense d) throws ServiceException {
        valider(d);
        try {
            if (!depenseDAO.modifier(d))
                throw new ServiceException("Dépense introuvable ou accès refusé.");
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la modification.", e);
        }
    }

    public void supprimer(int id, int utilisateurId) throws ServiceException {
        try {
            if (!depenseDAO.supprimer(id, utilisateurId))
                throw new ServiceException("Dépense introuvable ou accès refusé.");
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la suppression.", e);
        }
    }

    public Depense trouver(int id, int utilisateurId) throws ServiceException {
        try {
            Depense d = depenseDAO.trouverParId(id, utilisateurId);
            if (d == null) throw new ServiceException("Dépense introuvable.");
            return d;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la récupération.", e);
        }
    }

    public List<Depense> lister(int utilisateurId, FiltreDepense f) throws ServiceException {
        try {
            return depenseDAO.lister(utilisateurId, f);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la liste des dépenses.", e);
        }
    }

    public int compter(int utilisateurId, FiltreDepense f) throws ServiceException {
        try {
            return depenseDAO.compter(utilisateurId, f);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du comptage.", e);
        }
    }

    public BigDecimal totalPeriode(int uid, LocalDate debut, LocalDate fin) throws ServiceException {
        try { return depenseDAO.totalPeriode(uid, debut, fin); }
        catch (SQLException e) { throw new ServiceException("Erreur analytique.", e); }
    }

    public Map<String, BigDecimal> totalParCategorie(int uid, LocalDate debut, LocalDate fin) throws ServiceException {
        try { return depenseDAO.totalParCategorie(uid, debut, fin); }
        catch (SQLException e) { throw new ServiceException("Erreur analytique.", e); }
    }

    public Map<String, BigDecimal> evolutionMensuelle(int uid) throws ServiceException {
        try { return depenseDAO.evolutionMensuelle(uid); }
        catch (SQLException e) { throw new ServiceException("Erreur analytique.", e); }
    }

    // ---- Validation métier ----
    private void valider(Depense d) throws ServiceException {
        if (d.getMontant() == null || d.getMontant().compareTo(BigDecimal.ZERO) <= 0)
            throw new ServiceException("Le montant doit être strictement supérieur à 0.");
        if (d.getDateDepense() == null)
            throw new ServiceException("La date est obligatoire.");
        if (d.getDescription() == null || d.getDescription().isBlank())
            throw new ServiceException("La description est obligatoire.");
        if (d.getCategorieId() <= 0)
            throw new ServiceException("La catégorie est obligatoire.");
        try {
            if (!categorieDAO.appartientA(d.getCategorieId(), d.getUtilisateurId()))
                throw new ServiceException("Catégorie invalide ou non autorisée.");
        } catch (SQLException e) {
            throw new ServiceException("Erreur de validation de la catégorie.", e);
        }
    }
}
