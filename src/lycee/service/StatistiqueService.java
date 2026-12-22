package lycee.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import lycee.dao.AbsenceDAO;
import lycee.dao.ClasseDAO;
import lycee.dao.RetardDAO;
import lycee.exception.AccesRefuseException;
import lycee.exception.MetierException;
import lycee.model.Absence;
import lycee.model.Classe;
import lycee.model.Eleve;
import lycee.model.Retard;
import lycee.model.Utilisateur;

public class StatistiqueService {

    private final AbsenceDAO absenceDao;
    private final RetardDAO retardDao;
    private final ClasseDAO classeDao;

    public StatistiqueService(AbsenceDAO absenceDao, RetardDAO retardDao, ClasseDAO classeDao) {
        this.absenceDao = absenceDao;
        this.retardDao = retardDao;
        this.classeDao = classeDao;
    }

    // Les statistiques globales sont réservées à ceux qui voient tout l'historique
    private void exigerAccesComplet() throws MetierException {
        Utilisateur u = ControleAcces.exigerConnexion();
        if (!u.peutConsulterToutHistorique()) {
            throw new AccesRefuseException("consulter les statistiques");
        }
    }

    public int totalAbsences() throws MetierException {
        exigerAccesComplet();
        return absenceDao.trouverTous().size();
    }

    public int totalRetards() throws MetierException {
        exigerAccesComplet();
        return retardDao.trouverTous().size();
    }

    public double pourcentageAbsencesJustifiees() throws MetierException {
        exigerAccesComplet();
        List<Absence> absences = absenceDao.trouverTous();
        if (absences.isEmpty()) {
            return 0.0;
        }
        int justifiees = 0;
        for (Absence a : absences) {
            if (a.estJustifie()) {
                justifiees++;
            }
        }
        return 100.0 * justifiees / absences.size();
    }

    public double dureeMoyenneRetards() throws MetierException {
        exigerAccesComplet();
        List<Retard> retards = retardDao.trouverTous();
        if (retards.isEmpty()) {
            return 0.0;
        }
        int somme = 0;
        for (Retard r : retards) {
            somme += r.getDureeMinutes();
        }
        return (double) somme / retards.size();
    }

    // Map : nom de la classe -> nombre d'absences (TreeMap = triée par nom)
    public Map<String, Integer> absencesParClasse() throws MetierException {
        exigerAccesComplet();
        Map<String, Integer> resultat = classesAZero();
        for (Absence a : absenceDao.trouverTous()) {
            String nom = a.getSeance().getClasse().getNom();
            resultat.put(nom, resultat.getOrDefault(nom, 0) + 1);
        }
        return resultat;
    }

    public Map<String, Integer> retardsParClasse() throws MetierException {
        exigerAccesComplet();
        Map<String, Integer> resultat = classesAZero();
        for (Retard r : retardDao.trouverTous()) {
            String nom = r.getSeance().getClasse().getNom();
            resultat.put(nom, resultat.getOrDefault(nom, 0) + 1);
        }
        return resultat;
    }

    // Les n élèves avec le plus d'absences (du plus au moins absent)
    public List<Map.Entry<String, Integer>> elevesLesPlusAbsents(int n) throws MetierException {
        exigerAccesComplet();

        Map<String, Integer> compteur = new HashMap<>();
        for (Absence a : absenceDao.trouverTous()) {
            Eleve e = a.getEleve();
            String cle = e.getNomComplet() + " [" + e.getClasse().getNom() + "]";
            compteur.put(cle, compteur.getOrDefault(cle, 0) + 1);
        }

        List<Map.Entry<String, Integer>> liste = new ArrayList<>(compteur.entrySet());
        // tri : nombre d'absences décroissant, puis ordre alphabétique
        liste.sort((x, y) -> {
            int c = y.getValue() - x.getValue();
            return (c != 0) ? c : x.getKey().compareTo(y.getKey());
        });

        if (liste.size() > n) {
            return new ArrayList<>(liste.subList(0, n));
        }
        return liste;
    }

    // Toutes les classes démarrent à 0, pour que les classes sans absence apparaissent aussi
    private Map<String, Integer> classesAZero() throws MetierException {
        Map<String, Integer> resultat = new TreeMap<>();
        for (Classe c : classeDao.trouverTous()) {
            resultat.put(c.getNom(), 0);
        }
        return resultat;
    }
}