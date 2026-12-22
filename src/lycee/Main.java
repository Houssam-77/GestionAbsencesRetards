package lycee;

import javax.swing.SwingUtilities;

import lycee.controller.LoginController;
import lycee.dao.impl.UtilisateurDAOImpl;
import lycee.service.AuthService;
import lycee.view.LoginView;
import lycee.view.Style;

public class Main {

    public static void main(String[] args) {
        Style.installer();                          // thème et couleurs de l'application

        // Swing doit être lancé dans son propre thread
        SwingUtilities.invokeLater(() -> {
            LoginView vue = new LoginView();
            AuthService authService = new AuthService(new UtilisateurDAOImpl());
            new LoginController(vue, authService).demarrer();
        });
    }
}