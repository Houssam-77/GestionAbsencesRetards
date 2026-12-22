package lycee.service;

import lycee.dao.UtilisateurDAO;
import lycee.exception.AuthentificationException;
import lycee.exception.DatabaseException;
import lycee.exception.DonneesInvalidesException;
import lycee.model.Utilisateur;
import lycee.util.MotDePasseUtil;
import lycee.util.Session;

public class AuthService {

    private final UtilisateurDAO utilisateurDao;

    // Le service reçoit son DAO : il dépend de l'interface, pas de MySQL
    public AuthService(UtilisateurDAO utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public Utilisateur connecter(String login, String motDePasse)
            throws DonneesInvalidesException, AuthentificationException, DatabaseException {

        // 1. Champs obligatoires
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            throw new DonneesInvalidesException("Veuillez saisir votre login et votre mot de passe.");
        }

        // 2. Recherche de l'utilisateur
        String loginPropre = login.trim();
        Utilisateur u = utilisateurDao.trouverParLogin(loginPropre);

        // 3. Vérification : même message dans les deux cas, pour ne pas révéler si le login existe
        if (u == null || !u.authentifier(loginPropre, MotDePasseUtil.hacher(motDePasse))) {
            throw new AuthentificationException();
        }

        // 4. Connexion réussie
        Session.ouvrir(u);
        return u;
    }

    public void deconnecter() {
        Session.fermer();
    }
}