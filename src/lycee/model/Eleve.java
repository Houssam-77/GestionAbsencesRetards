package lycee.model;

import java.time.LocalDate;

public class Eleve extends Personne {

    private String codeMassar;
    private LocalDate dateNaissance;
    private Classe classe;

    public Eleve(int id, String nom, String prenom, String codeMassar,
                 LocalDate dateNaissance, Classe classe) {
        super(id, nom, prenom);
        this.codeMassar = codeMassar;
        this.dateNaissance = dateNaissance;
        this.classe = classe;
    }

    public String getCodeMassar() {
        return codeMassar;
    }

    public void setCodeMassar(String codeMassar) {
        this.codeMassar = codeMassar;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
    }

    @Override
    public String toString() {
        return super.toString() + " - " + codeMassar;
    }
}