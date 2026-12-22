package lycee.controller;

import lycee.exception.MetierException;
import lycee.service.AuthService;
import lycee.util.Session;
import lycee.view.LoginView;
import lycee.view.MainView;

public class LoginController {

    private final LoginView vue;
    private final AuthService authService;

    public LoginController(LoginView vue, AuthService authService) {
        this.vue = vue;
        this.authService = authService;

        // clic sur "Se connecter" (ou touche Entrée) -> méthode connecter()
        this.vue.ajouterEcouteurConnexion(e -> connecter());
    }

    public void demarrer() {
        vue.setVisible(true);
    }

    private void connecter() {
        try {
            authService.connecter(vue.getLogin(), vue.getMotDePasse());

            // Succès : on ferme le login et on ouvre la fenêtre principale
            vue.dispose();
            MainView principale = new MainView(Session.getUtilisateurConnecte());
            new MainController(principale, authService);
            principale.setVisible(true);

        } catch (MetierException e) {
            // Toutes nos erreurs métier arrivent ici avec un message lisible
            vue.afficherErreur(e.getMessage());
            vue.viderMotDePasse();
        }
    }
}