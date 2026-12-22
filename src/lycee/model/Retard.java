package lycee.model;

import java.time.LocalDate;
import lycee.exception.DureeRetardInvalideException;
public class Retard implements Justifiable {

    private int id;
    private Eleve eleve;
    private Seance seance;
    private int dureeMinutes;
    private LocalDate dateEnregistrement;
    private StatutJustification statut;
    private String motif;

        public Retard(int id, Eleve eleve, Seance seance, int dureeMinutes)
            throws DureeRetardInvalideException {
        this.id = id;
        this.eleve = eleve;
        this.seance = seance;
        setDureeMinutes(dureeMinutes);                        // passe par la vérification
        this.dateEnregistrement = LocalDate.now();
        this.statut = StatutJustification.NON_JUSTIFIEE;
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

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(int dureeMinutes) throws DureeRetardInvalideException {
        if (dureeMinutes <= 0) {
            throw new DureeRetardInvalideException(dureeMinutes);
        }
        this.dureeMinutes = dureeMinutes;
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