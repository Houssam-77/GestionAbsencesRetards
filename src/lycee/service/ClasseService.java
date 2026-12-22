package lycee.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lycee.dao.ClasseDAO;
import lycee.dao.EleveDAO;
import lycee.exception.DonneesInvalidesException;
import lycee.exception.DoublonException;
import lycee.exception.MetierException;
import lycee.model.Classe;

public class ClasseService {

    private static final String ACTION = "gérer les classes";

    private final ClasseDAO classeDao;
    private final EleveDAO eleveDao;

    public ClasseService(ClasseDAO classeDao, EleveDAO eleveDao) {
        this.classeDao = classeDao;
        this.eleveDao = eleveDao;
    }

    public Classe ajouter(String nom, String niveau) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);
        verifierChamps(nom, niveau);

        if (nomDejaUtilise(nom.trim(), 0)) {
            throw new DoublonException("Une classe portant ce nom existe déjà.");
        }
        Classe classe = new Classe(0, nom.trim(), niveau.trim());
        classeDao.ajouter(classe);
        return classe;
    }

    public void modifier(int id, String nom, String niveau) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);
        verifierChamps(nom, niveau);

        if (classeDao.trouverParId(id) == null) {
            throw new DonneesInvalidesException("Classe introuvable.");
        }
        if (nomDejaUtilise(nom.trim(), id)) {
            throw new DoublonException("Une classe portant ce nom existe déjà.");
        }
        classeDao.modifier(new Classe(id, nom.trim(), niveau.trim()));
    }

    public void supprimer(int id) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);

        if (!eleveDao.trouverParClasse(id).isEmpty()) {
            throw new DonneesInvalidesException(
                    "Impossible de supprimer : cette classe contient encore des élèves.");
        }
        classeDao.supprimer(id);
    }

    public List<Classe> listerToutes() throws MetierException {
        ControleAcces.exigerConnexion();
        return classeDao.trouverTous();
    }

    private void verifierChamps(String nom, String niveau) throws DonneesInvalidesException {
        if (nom == null || nom.isBlank()) {
            throw new DonneesInvalidesException("Le nom de la classe est obligatoire.");
        }
        if (niveau == null || niveau.isBlank()) {
            throw new DonneesInvalidesException("Le niveau de la classe est obligatoire.");
        }
    }

    // Set : aucun doublon possible, et contains() est rapide
    private boolean nomDejaUtilise(String nom, int idAIgnorer) throws MetierException {
        Set<String> noms = new HashSet<>();
        for (Classe c : classeDao.trouverTous()) {
            if (c.getId() != idAIgnorer) {
                noms.add(c.getNom().toLowerCase());
            }
        }
        return noms.contains(nom.toLowerCase());
    }
}