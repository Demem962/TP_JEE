package com.depenses.service;

import com.depenses.dao.CategorieDAO;
import com.depenses.model.Categorie;

import java.sql.SQLException;
import java.util.List;

public class CategorieService {

    private final CategorieDAO dao = new CategorieDAO();

    public Categorie ajouter(String nom, int utilisateurId) throws ServiceException {
        if (nom == null || nom.isBlank()) throw new ServiceException("Le nom de la catégorie est obligatoire.");
        try {
            return dao.creer(new Categorie(nom.trim(), utilisateurId));
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la création de la catégorie.", e);
        }
    }

    public List<Categorie> lister(int utilisateurId) throws ServiceException {
        try { return dao.listerParUtilisateur(utilisateurId); }
        catch (SQLException e) { throw new ServiceException("Erreur lors du chargement des catégories.", e); }
    }

    public void renommer(int id, int utilisateurId, String nouveauNom) throws ServiceException {
        if (nouveauNom == null || nouveauNom.isBlank()) throw new ServiceException("Le nom ne peut pas être vide.");
        try { dao.renommer(id, utilisateurId, nouveauNom.trim()); }
        catch (SQLException e) { throw new ServiceException("Erreur lors du renommage.", e); }
    }

    public void supprimer(int id, int utilisateurId, Integer reclasserVersId) throws ServiceException {
        try {
            if (dao.estUtilisee(id, utilisateurId)) {
                if (reclasserVersId == null)
                    throw new ServiceException("Cette catégorie contient des dépenses. Veuillez indiquer une catégorie de reclassement.");
                dao.reclasser(id, reclasserVersId, utilisateurId);
            }
            dao.supprimer(id, utilisateurId);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la suppression.", e);
        }
    }
}
