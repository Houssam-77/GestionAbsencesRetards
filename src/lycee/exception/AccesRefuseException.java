package lycee.exception;

public class AccesRefuseException extends MetierException {

    public AccesRefuseException(String action) {
        super("Accès refusé : vous n'avez pas le droit de " + action + ".");
    }
}