package lycee.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import lycee.exception.DatabaseException;

public class ConnexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/gestion_absences?useUnicode=true&characterEncoding=UTF-8";
    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = "";   // XAMPP : pas de mot de passe par défaut

    // Constructeur privé : on n'a jamais besoin de créer un objet ConnexionBD
    private ConnexionBD() {
    }

    public static Connection getConnexion() throws DatabaseException {
        try {
            return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
        } catch (SQLException e) {
            throw new DatabaseException(
                "Impossible de se connecter à la base de données. "
                + "Vérifiez que MySQL est démarré dans XAMPP.", e);
        }
    }
}