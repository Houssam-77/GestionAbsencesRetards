package lycee.model;

public class Surveillant extends Utilisateur {

    public Surveillant(int id, String nom, String prenom, String login, String motDePasse) {
        super(id, nom, prenom, login, motDePasse);
    }

    @Override
    public String getRole() {
        return "SURVEILLANT";
    }

    @Override
    public boolean peutGererUtilisateurs() {
        return false;
    }

    @Override
    public boolean peutEnregistrerAbsences() {
        return true;
    }
}