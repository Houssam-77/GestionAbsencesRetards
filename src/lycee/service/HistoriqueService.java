package lycee.service;

import java.util.ArrayList;
import java.util.List;

import lycee.dao.AbsenceDAO;
import lycee.dao.RetardDAO;
import lycee.exception.MetierException;
import lycee.model.Absence;
import lycee.model.Retard;
import lycee.model.Seance;
import lycee.model.Utilisateur;

public class HistoriqueService {

    private final AbsenceDAO absenceDao;
    private final RetardDAO retardDao;

    public HistoriqueService(AbsenceDAO absenceDao, RetardDAO retardDao) {
        this.absenceDao = absenceDao;
        this.retardDao = retardDao;
    }

    public List<Absence> absences() throws MetierException {
        Utilisateur u = ControleAcces.exigerConnexion();
        return filtrerAbsences(u, absenceDao.trouverTous());
    }

    public List<Absence> absencesDeLEleve(int idEleve) throws MetierException {
        Utilisateur u = ControleAcces.exigerConnexion();
        return filtrerAbsences(u, absenceDao.trouverParEleve(idEleve));
    }

    public List<Retard> retards() throws MetierException {
        Utilisateur u = ControleAcces.exigerConnexion();
        return filtrerRetards(u, retardDao.trouverTous());
    }

    public List<Retard> retardsDeLEleve(int idEleve) throws MetierException {
        Utilisateur u = ControleAcces.exigerConnexion();
        return filtrerRetards(u, retardDao.trouverParEleve(idEleve));
    }

    private List<Absence> filtrerAbsences(Utilisateur u, List<Absence> toutes) {
        List<Absence> visibles = new ArrayList<>();
        for (Absence a : toutes) {
            if (peutVoir(u, a.getSeance())) {
                visibles.add(a);
            }
        }
        return visibles;
    }

    private List<Retard> filtrerRetards(Utilisateur u, List<Retard> tous) {
        List<Retard> visibles = new ArrayList<>();
        for (Retard r : tous) {
            if (peutVoir(u, r.getSeance())) {
                visibles.add(r);
            }
        }
        return visibles;
    }

    // Règle : voir tout (polymorphisme) OU être l'enseignant de la séance
    private boolean peutVoir(Utilisateur u, Seance seance) {
        return u.peutConsulterToutHistorique()
                || seance.getEnseignant().getId() == u.getId();
    }
}