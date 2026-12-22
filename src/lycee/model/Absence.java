package lycee.model;

import java.time.LocalDate;

public class Absence implements Justifiable {

    private int id;
    private Eleve eleve;
    private Seance seance;
    private LocalDate dateEnregistrement;
    private StatutJustification statut;
    private String motif;

    public Absence(int id, Eleve eleve, Seance seance) {
        this.id = id;
        this.eleve = eleve;
        this.seance = seance;
        this.dateEnregistrement = LocalDate.now();            // date du jour
        this.statut = StatutJustification.NON_JUSTIFIEE;      // par défaut
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Eleve getEleve() {
        return eleve;
    }

    public void setEleve(Eleve eleve) {
        this.eleve = eleve;
    }

    public Seance getSeance() {
        return seance;
    }

    public void setSeance(Seance seance) {
        this.seance = seance;
    }

    public LocalDate getDateEnregistrement() {
        return dateEnregistrement;
    }

    public void setDateEnregistrement(LocalDate dateEnregistrement) {
        this.dateEnregistrement = dateEnregistrement;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public void setStatut(StatutJustification statut) {
        this.statut = statut;
    }

    // ----- Méthodes de l'interface Justifiable -----

    @Override
    public void justifier(String motif) {
        this.motif = motif;
        this.statut = StatutJustification.JUSTIFIEE;
    }

    @Override
    public boolean estJustifie() {
        return statut == StatutJustification.JUSTIFIEE;
    }

    @Override
    public StatutJustification getStatut() {
        return statut;
    }
}