package lycee.model;

public class Administrateur extends Utilisateur {

    public Administrateur(int id, String nom, String prenom, String login, String motDePasse) {
        super(id, nom, prenom, login, motDePasse);
    }

    @Override
    public String getRole() {
        return "ADMINISTRATEUR";
    }

    @Override
    public boolean peutGererUtilisateurs() {
        return true;
    }

    @Override
    public boolean peutEnregistrerAbsences() {
        return false;
    }
}