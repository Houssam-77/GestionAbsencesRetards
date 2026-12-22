package lycee.model;

import java.util.ArrayList;
import java.util.List;

public class Classe {

    private int id;
    private String nom;
    private String niveau;

    // Associations : une classe contient plusieurs élèves et plusieurs séances
    private List<Eleve> eleves = new ArrayList<>();
    private List<Seance> seances = new ArrayList<>();

    public Classe(int id, String nom, String niveau) {
        this.id = id;
        this.nom = nom;
        this.niveau = niveau;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public void ajouterEleve(Eleve e) {
        if (e != null && !eleves.contains(e)) {
            eleves.add(e);
            e.setClasse(this);
        }
    }

    public void retirerEleve(Eleve e) {
        if (eleves.remove(e)) {
            e.setClasse(null);
        }
    }

    public void ajouterSeance(Seance s) {
        if (s != null && !seances.contains(s)) {
            seances.add(s);
            s.setClasse(this);
        }
    }

    public List<Eleve> getEleves() {
        return new ArrayList<>(eleves);
    }

    public List<Seance> getSeances() {
        return new ArrayList<>(seances);
    }

    @Override
    public String toString() {
        return nom + " (" + niveau + ")";
    }
}