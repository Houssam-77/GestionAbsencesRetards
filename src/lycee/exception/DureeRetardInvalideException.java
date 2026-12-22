package lycee.exception;

public class DureeRetardInvalideException extends MetierException {

    public DureeRetardInvalideException(int dureeSaisie) {
        super("La durée du retard doit être strictement positive (valeur reçue : "
                + dureeSaisie + " minute(s)).");
    }
}