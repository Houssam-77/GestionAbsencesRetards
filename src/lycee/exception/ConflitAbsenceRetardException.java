package lycee.exception;

public class ConflitAbsenceRetardException extends MetierException {

    // enregistrementExistant vaut "absence" ou "retard"
    public ConflitAbsenceRetardException(String enregistrementExistant) {
        super("Impossible : cet élève est déjà enregistré en "
                + enregistrementExistant + " pour cette séance.");
    }
}