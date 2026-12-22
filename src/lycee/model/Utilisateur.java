package lycee.model;

public abstract class Utilisateur extends Personne {

    private String login;
    private String motDePasse;   // contiendra le mot de passe haché (SHA-256)

    public Utilisateur(int id, String nom, String prenom, String login, String motDePasse) {
        super(id, nom, prenom);
        this.login = login;
        this.motDePasse = motDePasse;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public boolean authentifier(String login, String motDePasse) {
        return this.login.equals(login) && this.motDePasse.equals(motDePasse);
    }

    // Méthodes abstraites : chaque sous-classe donne sa propre réponse
        // Par défaut, un utilisateur n'a pas de spécialité (seuls les enseignants en ont)
    public String getSpecialite() {
        return null;
    }
    
    public abstract String getRole();

    public abstract boolean peutGererUtilisateurs();

    public abstract boolean peutEnregistrerAbsences();
    
    public boolean peutConsulterToutHistorique() {
        return true;
    }

}