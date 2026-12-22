package lycee.util;

import lycee.model.Utilisateur;

public class Session {

    private static Utilisateur utilisateurConnecte;

    private Session() {
    }

    public static void ouvrir(Utilisateur u) {
        utilisateurConnecte = u;
    }

    public static void fermer() {
        utilisateurConnecte = null;
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }
}