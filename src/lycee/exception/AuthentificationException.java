package lycee.exception;

public class AuthentificationException extends MetierException {

    public AuthentificationException() {
        super("Login ou mot de passe incorrect.");
    }

    public AuthentificationException(String message) {
        super(message);
    }
}