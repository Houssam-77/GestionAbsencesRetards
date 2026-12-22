package lycee.service;

import java.util.List;

import lycee.dao.AbsenceDAO;
import lycee.dao.EleveDAO;
import lycee.dao.RetardDAO;
import lycee.dao.SeanceDAO;
import lycee.exception.ConflitAbsenceRetardException;
import lycee.exception.DonneesInvalidesException;
import lycee.exception.DoublonException;
import lycee.exception.MetierException;
import lycee.model.Absence;
import lycee.model.Eleve;
import lycee.model.Seance;

public class AbsenceService {

    private final AbsenceDAO absenceDao;
    private final RetardDAO retardDao;
    private final EleveDAO eleveDao;
    private final SeanceDAO seanceDao;

    public AbsenceService(AbsenceDAO absenceDao, RetardDAO retardDao,
                          EleveDAO eleveDao, SeanceDAO seanceDao) {
        this.absenceDao = absenceDao;
        this.retardDao = retardDao;
        this.eleveDao = eleveDao;
        this.seanceDao = seanceDao;
    }

    public Absence enregistrer(int idEleve, int idSeance) throws MetierException {
        // 1. Droits
        ControleAcces.exigerDroitEnregistrement("saisir une absence");

        // 2. Les données existent
        Eleve eleve = eleveDao.trouverParId(idEleve);
        if (eleve == null) {
            throw new DonneesInvalidesException("Élève introuvable.");
        }
        Seance seance = seanceDao.trouverParId(idSeance);
        if (seance == null) {
            throw new DonneesInvalidesException("Séance introuvable.");
        }

        // 3. L'élève appartient à la classe de la séance
        if (eleve.getClasse().getId() != seance.getClasse().getId()) {
            throw new DonneesInvalidesException(
                    "Cet élève n'appartient pas à la classe de cette séance.");
        }

        // 4. Pas de doublon
        if (absenceDao.trouverParEleveEtSeance(idEleve, idSeance) != null) {
            throw new DoublonException(
                    "Une absence est déjà enregistrée pour cet élève et cette séance.");
        }

        // 5. Pas à la fois absent et en retard
        if (retardDao.trouverParEleveEtSeance(idEleve, idSeance) != null) {
            throw new ConflitAbsenceRetardException("retard");
        }

        // 6. Enregistrement
        Absence absence = new Absence(0, eleve, seance);
        absenceDao.ajouter(absence);
        return absence;
    }

    public void justifier(int idAbsence, String motif) throws MetierException {
        ControleAcces.exigerDroitEnregistrement("justifier une absence");

        if (motif == null || motif.isBlank()) {
            throw new DonneesInvalidesException("Le motif de justification est obligatoire.");
        }
        Absence absence = absenceDao.trouverParId(idAbsence);
        if (absence == null) {
            throw new DonneesInvalidesException("Absence introuvable.");
        }

        absence.justifier(motif.trim());     // méthode de l'interface Justifiable
        absenceDao.modifier(absence);
    }

    public void supprimer(int idAbsence) throws MetierException {
        ControleAcces.exigerDroitEnregistrement("supprimer une absence");
        absenceDao.supprimer(idAbsence);
    }

    public List<Absence> listerToutes() throws MetierException {
        ControleAcces.exigerConnexion();
        return absenceDao.trouverTous();
    }

    // Absences d'une séance (pour l'écran de saisie)
    public List<Absence> listerParSeance(int idSeance) throws MetierException {
        ControleAcces.exigerConnexion();
        return absenceDao.trouverParSeance(idSeance);
    }

}