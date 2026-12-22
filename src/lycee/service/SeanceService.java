package lycee.service;

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lycee.dao.ClasseDAO;
import lycee.dao.SeanceDAO;
import lycee.dao.UtilisateurDAO;
import lycee.exception.DonneesInvalidesException;
import lycee.exception.MetierException;
import lycee.model.Classe;
import lycee.model.Enseignant;
import lycee.model.Seance;
import lycee.model.Utilisateur;

public class SeanceService {

    private static final String ACTION = "gérer les séances";

    private final SeanceDAO seanceDao;
    private final ClasseDAO classeDao;
    private final UtilisateurDAO utilisateurDao;

    public SeanceService(SeanceDAO seanceDao, ClasseDAO classeDao, UtilisateurDAO utilisateurDao) {
        this.seanceDao = seanceDao;
        this.classeDao = classeDao;
        this.utilisateurDao = utilisateurDao;
    }

    public Seance ajouter(LocalDate date, LocalTime heureDebut, LocalTime heureFin,
                          String matiere, int idClasse, int idEnseignant) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);

        Seance seance = construire(0, date, heureDebut, heureFin, matiere, idClasse, idEnseignant);
        seanceDao.ajouter(seance);
        return seance;
    }

    public void modifier(int id, LocalDate date, LocalTime heureDebut, LocalTime heureFin,
                         String matiere, int idClasse, int idEnseignant) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);

        if (seanceDao.trouverParId(id) == null) {
            throw new DonneesInvalidesException("Séance introuvable.");
        }
        Seance seance = construire(id, date, heureDebut, heureFin, matiere, idClasse, idEnseignant);
        seanceDao.modifier(seance);
    }

    public void supprimer(int id) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);
        seanceDao.supprimer(id);
    }

    public List<Seance> listerToutes() throws MetierException {
        ControleAcces.exigerConnexion();
        return seanceDao.trouverTous();
    }

    public List<Seance> listerParClasse(int idClasse) throws MetierException {
        ControleAcces.exigerConnexion();
        return seanceDao.trouverParClasse(idClasse);
    }

    private Seance construire(int id, LocalDate date, LocalTime heureDebut, LocalTime heureFin,
                              String matiere, int idClasse, int idEnseignant) throws MetierException {
        if (date == null) {
            throw new DonneesInvalidesException("La date de la séance est obligatoire.");
        }
        if (heureDebut == null || heureFin == null) {
            throw new DonneesInvalidesException("Les heures de début et de fin sont obligatoires.");
        }
        if (!heureFin.isAfter(heureDebut)) {
            throw new DonneesInvalidesException(
                    "L'heure de fin doit être postérieure à l'heure de début.");
        }
        if (matiere == null || matiere.isBlank()) {
            throw new DonneesInvalidesException("La matière est obligatoire.");
        }

        Classe classe = classeDao.trouverParId(idClasse);
        if (classe == null) {
            throw new DonneesInvalidesException("Classe introuvable.");
        }

        // L'utilisateur choisi doit exister ET avoir le rôle ENSEIGNANT
        Utilisateur u = utilisateurDao.trouverParId(idEnseignant);
        if (u == null || !"ENSEIGNANT".equals(u.getRole())) {
            throw new DonneesInvalidesException("Enseignant introuvable.");
        }
        Enseignant enseignant = (Enseignant) u;   // sûr : le rôle vient d'être vérifié

        return new Seance(id, date, heureDebut, heureFin, matiere.trim(), classe, enseignant);
    }

    // Utilisateurs ayant le rôle ENSEIGNANT (pour la liste déroulante)
    public List<Utilisateur> listerEnseignants() throws MetierException {
        ControleAcces.exigerConnexion();
        List<Utilisateur> enseignants = new ArrayList<>();
        for (Utilisateur u : utilisateurDao.trouverTous()) {
            if ("ENSEIGNANT".equals(u.getRole())) {
                enseignants.add(u);
            }
        }
        return enseignants;
    }

}