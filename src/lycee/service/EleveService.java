package lycee.service;

import java.time.LocalDate;
import java.util.List;

import lycee.dao.ClasseDAO;
import lycee.dao.EleveDAO;
import lycee.exception.DonneesInvalidesException;
import lycee.exception.DoublonException;
import lycee.exception.MetierException;
import lycee.model.Classe;
import lycee.model.Eleve;

public class EleveService {

    private static final String ACTION = "gérer les élèves";

    private final EleveDAO eleveDao;
    private final ClasseDAO classeDao;

    public EleveService(EleveDAO eleveDao, ClasseDAO classeDao) {
        this.eleveDao = eleveDao;
        this.classeDao = classeDao;
    }

    public Eleve ajouter(String nom, String prenom, String codeMassar,
                         LocalDate dateNaissance, int idClasse) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);

        Eleve eleve = construire(0, nom, prenom, codeMassar, dateNaissance, idClasse);
        eleveDao.ajouter(eleve);
        return eleve;
    }

    public void modifier(int id, String nom, String prenom, String codeMassar,
                         LocalDate dateNaissance, int idClasse) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);

        if (eleveDao.trouverParId(id) == null) {
            throw new DonneesInvalidesException("Élève introuvable.");
        }
        Eleve eleve = construire(id, nom, prenom, codeMassar, dateNaissance, idClasse);
        eleveDao.modifier(eleve);
    }

    public void supprimer(int id) throws MetierException {
        ControleAcces.exigerDroitAdministration(ACTION);
        eleveDao.supprimer(id);
    }

    public List<Eleve> listerTous() throws MetierException {
        ControleAcces.exigerConnexion();
        return eleveDao.trouverTous();
    }

    public List<Eleve> listerParClasse(int idClasse) throws MetierException {
        ControleAcces.exigerConnexion();
        return eleveDao.trouverParClasse(idClasse);
    }

    // Vérifie tous les champs et fabrique l'élève (utilisé par ajouter et modifier)
    private Eleve construire(int id, String nom, String prenom, String codeMassar,
                             LocalDate dateNaissance, int idClasse) throws MetierException {
        if (nom == null || nom.isBlank()) {
            throw new DonneesInvalidesException("Le nom de l'élève est obligatoire.");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new DonneesInvalidesException("Le prénom de l'élève est obligatoire.");
        }
        if (codeMassar == null || codeMassar.isBlank()) {
            throw new DonneesInvalidesException("Le code Massar est obligatoire.");
        }
        if (dateNaissance == null) {
            throw new DonneesInvalidesException("La date de naissance est obligatoire.");
        }
        if (dateNaissance.isAfter(LocalDate.now())) {
            throw new DonneesInvalidesException("La date de naissance ne peut pas être dans le futur.");
        }

        Classe classe = classeDao.trouverParId(idClasse);
        if (classe == null) {
            throw new DonneesInvalidesException("Classe introuvable.");
        }

        String massar = codeMassar.trim().toUpperCase();
        Eleve existant = eleveDao.trouverParCodeMassar(massar);
        if (existant != null && existant.getId() != id) {
            throw new DoublonException("Ce code Massar est déjà utilisé.");
        }

        return new Eleve(id, nom.trim(), prenom.trim(), massar, dateNaissance, classe);
    }
}