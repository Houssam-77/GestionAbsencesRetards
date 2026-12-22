package lycee.service;

import java.util.List;

import lycee.dao.UtilisateurDAO;
import lycee.exception.AccesRefuseException;
import lycee.exception.DonneesInvalidesException;
import lycee.exception.DoublonException;
import lycee.exception.MetierException;
import lycee.model.Administrateur;
import lycee.model.Enseignant;
import lycee.model.Surveillant;
import lycee.model.Utilisateur;
import lycee.util.MotDePasseUtil;
import lycee.util.Session;

public class UtilisateurService {

    private static final String ACTION = "gérer les utilisateurs";

    private final UtilisateurDAO utilisateurDao;

    public UtilisateurService(UtilisateurDAO utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public Utilisateur ajouter(String role, String nom, String prenom, String login,
                               String motDePasse, String specialite) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);

        if (nom == null || nom.isBlank()) {
            throw new DonneesInvalidesException("Le nom est obligatoire.");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new DonneesInvalidesException("Le prénom est obligatoire.");
        }
        if (login == null || login.isBlank()) {
            throw new DonneesInvalidesException("Le login est obligatoire.");
        }
        if (motDePasse == null || motDePasse.length() < 6) {
            throw new DonneesInvalidesException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        if (utilisateurDao.trouverParLogin(login.trim()) != null) {
            throw new DoublonException("Ce login est déjà utilisé.");
        }

        String hash = MotDePasseUtil.hacher(motDePasse);
        String r = (role == null) ? "" : role.trim().toUpperCase();
        Utilisateur u;

        switch (r) {
            case "ADMINISTRATEUR":
                u = new Administrateur(0, nom.trim(), prenom.trim(), login.trim(), hash);
                break;
            case "SURVEILLANT":
                u = new Surveillant(0, nom.trim(), prenom.trim(), login.trim(), hash);
                break;
            case "ENSEIGNANT":
                if (specialite == null || specialite.isBlank()) {
                    throw new DonneesInvalidesException("La spécialité de l'enseignant est obligatoire.");
                }
                u = new Enseignant(0, nom.trim(), prenom.trim(), login.trim(), hash, specialite.trim());
                break;
            default:
                throw new DonneesInvalidesException("Rôle invalide.");
        }

        utilisateurDao.ajouter(u);
        return u;
    }

    public void supprimer(int id) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);

        if (Session.getUtilisateurConnecte().getId() == id) {
            throw new AccesRefuseException("supprimer votre propre compte");
        }
        utilisateurDao.supprimer(id);
    }

    public List<Utilisateur> listerTous() throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);
        return utilisateurDao.trouverTous();
    }
}