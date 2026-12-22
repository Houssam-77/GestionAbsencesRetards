package lycee.model;

public class Enseignant extends Utilisateur {

    private String specialite;

    public Enseignant(int id, String nom, String prenom, String login, String motDePasse, String specialite) {
        super(id, nom, prenom, login, motDePasse);
        this.specialite = specialite;
    }
    @Override
    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    @Override
    public String getRole() {
        return "ENSEIGNANT";
    }

    @Override
    public boolean peutGererUtilisateurs() {
        return false;
    }

    @Override
    public boolean peutEnregistrerAbsences() {
        return false;
    }

    @Override
    public String toString() {
        return super.toString() + " - Enseignant de " + specialite;
    }
    @Override
    public boolean peutConsulterToutHistorique() {
        return false;   // un enseignant ne voit que ses propres séances
    }

}