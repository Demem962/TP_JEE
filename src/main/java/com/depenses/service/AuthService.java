package com.depenses.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.depenses.dao.CategorieDAO;
import com.depenses.dao.UtilisateurDAO;
import com.depenses.model.Utilisateur;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final CategorieDAO   categorieDAO   = new CategorieDAO();

    /** Inscription : hash le MDP, crée l'utilisateur et ses catégories par défaut. */
    public Utilisateur inscrire(String nomAffichage, String email, String motDePasse)
            throws ServiceException {
        try {
            if (utilisateurDAO.emailExiste(email))
                throw new ServiceException("Cet email est déjà utilisé.");

            String hash = BCrypt.withDefaults().hashToString(12, motDePasse.toCharArray());
            Utilisateur u = new Utilisateur(nomAffichage, email, hash);
            utilisateurDAO.creer(u);
            categorieDAO.creerDefaut(u.getId());
            return u;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'inscription : " + e.getMessage(), e);
        }
    }

    /** Connexion : vérifie email + MDP haché. */
    public Utilisateur connecter(String email, String motDePasse) throws ServiceException {
        try {
            Optional<Utilisateur> opt = utilisateurDAO.trouverParEmail(email);
            if (opt.isEmpty())
                throw new ServiceException("Email ou mot de passe incorrect.");

            Utilisateur u = opt.get();
            BCrypt.Result result = BCrypt.verifyer().verify(motDePasse.toCharArray(), u.getMotDePasse());
            if (!result.verified)
                throw new ServiceException("Email ou mot de passe incorrect.");

            return u;
        } catch (SQLException e) {
            throw new ServiceException("Erreur serveur lors de la connexion.", e);
        }
    }

    /** Mise à jour du profil. */
    public void mettreAJourProfil(int userId, String nom, String devise) throws ServiceException {
        try {
            utilisateurDAO.mettreAJourProfil(userId, nom, devise);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de mettre à jour le profil.", e);
        }
    }

    /** Réinitialisation du mot de passe (simple, sans email). */
    public void reinitialiserMotDePasse(int userId, String nouveauMdp) throws ServiceException {
        try {
            String hash = BCrypt.withDefaults().hashToString(12, nouveauMdp.toCharArray());
            utilisateurDAO.mettreAJourMotDePasse(userId, hash);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de modifier le mot de passe.", e);
        }
    }
}
