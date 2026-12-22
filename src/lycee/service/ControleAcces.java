package lycee.service;

import lycee.exception.AccesRefuseException;
import lycee.exception.AuthentificationException;
import lycee.model.Utilisateur;
import lycee.util.Session;

public class ControleAcces {

    private ControleAcces() {
    }

    // L'utilisateur doit être connecté
    public static Utilisateur exigerConnexion() throws AuthentificationException {
        Utilisateur u = Session.getUtilisateurConnecte();
        if (u == null) {
            throw new AuthentificationException("Veuillez vous connecter pour continuer.");
        }
        return u;
    }

    // Connecté ET autorisé à enregistrer absences et retards
    public static void exigerDroitEnregistrement(String action)
            throws AuthentificationException, AccesRefuseException {
        Utilisateur u = exigerConnexion();
        if (!u.peutEnregistrerAbsences()) {
            throw new AccesRefuseException(action);
        }
    }

    // Connecté ET autorisé à administrer (classes, élèves, séances, utilisateurs)
    public static void exigerDroitAdministration(String action)
            throws AuthentificationException, AccesRefuseException {
        Utilisateur u = exigerConnexion();
        if (!u.peutGererUtilisateurs()) {        // polymorphisme, sans instanceof
            throw new AccesRefuseException(action);
        }
    }
}