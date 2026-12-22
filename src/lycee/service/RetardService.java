package lycee.service;

import java.util.List;

import lycee.dao.AbsenceDAO;
import lycee.dao.EleveDAO;
import lycee.dao.RetardDAO;
import lycee.dao.SeanceDAO;
import lycee.exception.ConflitAbsenceRetardException;
import lycee.exception.DonneesInvalidesException;
import lycee.exception.DoublonException;
import lycee.exception.DureeRetardInvalideException;
import lycee.exception.MetierException;
import lycee.model.Eleve;
import lycee.model.Retard;
import lycee.model.Seance;

public class RetardService {

    private final AbsenceDAO absenceDao;
    private final RetardDAO retardDao;
    private final EleveDAO eleveDao;
    private final SeanceDAO seanceDao;

    public RetardService(AbsenceDAO absenceDao, RetardDAO retardDao,
                         EleveDAO eleveDao, SeanceDAO seanceDao) {
        this.absenceDao = absenceDao;
        this.retardDao = retardDao;
        this.eleveDao = eleveDao;
        this.seanceDao = seanceDao;
    }

    public Retard enregistrer(int idEleve, int idSeance, int dureeMinutes) throws MetierException {
        // 1. Droits
        ControleAcces.exigerDroitEnregistrement("saisir un retard");

        // 2. Durée strictement positive
        if (dureeMinutes <= 0) {
            throw new DureeRetardInvalideException(dureeMinutes);
        }

        // 3. Les données existent
        Eleve eleve = eleveDao.trouverParId(idEleve);
        if (eleve == null) {
            throw new DonneesInvalidesException("Élève introuvable.");
        }
        Seance seance = seanceDao.trouverParId(idSeance);
        if (seance == null) {
            throw new DonneesInvalidesException("Séance introuvable.");
        }

        // 4. L'élève appartient à la classe de la séance
        if (eleve.getClasse().getId() != seance.getClasse().getId()) {
            throw new DonneesInvalidesException(
                    "Cet élève n'appartient pas à la classe de cette séance.");
        }

        // 5. Pas de doublon
        if (retardDao.trouverParEleveEtSeance(idEleve, idSeance) != null) {
            throw new DoublonException(
                    "Un retard est déjà enregistré pour cet élève et cette séance.");
        }

        // 6. Pas à la fois en retard et absent
        if (absenceDao.trouverParEleveEtSeance(idEleve, idSeance) != null) {
            throw new ConflitAbsenceRetardException("absence");
        }

        // 7. Enregistrement
        Retard retard = new Retard(0, eleve, seance, dureeMinutes);
        retardDao.ajouter(retard);
        return retard;
    }

    public void justifier(int idRetard, String motif) throws MetierException {
        ControleAcces.exigerDroitEnregistrement("justifier un retard");

        if (motif == null || motif.isBlank()) {
            throw new DonneesInvalidesException("Le motif de justification est obligatoire.");
        }
        Retard retard = retardDao.trouverParId(idRetard);
        if (retard == null) {
            throw new DonneesInvalidesException("Retard introuvable.");
        }

        retard.justifier(motif.trim());
        retardDao.modifier(retard);
    }

    public void modifierDuree(int idRetard, int nouvelleDuree) throws MetierException {
        ControleAcces.exigerDroitEnregistrement("modifier un retard");

        Retard retard = retardDao.trouverParId(idRetard);
        if (retard == null) {
            throw new DonneesInvalidesException("Retard introuvable.");
        }

        retard.setDureeMinutes(nouvelleDuree);   // lance DureeRetardInvalideException si <= 0
        retardDao.modifier(retard);
    }

    public void supprimer(int idRetard) throws MetierException {
        ControleAcces.exigerDroitEnregistrement("supprimer un retard");
        retardDao.supprimer(idRetard);
    }

    public List<Retard> listerTous() throws MetierException {
        ControleAcces.exigerConnexion();
        return retardDao.trouverTous();
    }

    // Retards d'une séance (pour l'écran de saisie)
    public List<Retard> listerParSeance(int idSeance) throws MetierException {
        ControleAcces.exigerConnexion();
        return retardDao.trouverParSeance(idSeance);
    }



}