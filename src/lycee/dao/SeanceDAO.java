package lycee.dao;

import java.util.List;

import lycee.exception.DatabaseException;
import lycee.model.Seance;

public interface SeanceDAO {

    void ajouter(Seance s) throws DatabaseException;

    Seance trouverParId(int id) throws DatabaseException;    // null si introuvable

    List<Seance> trouverTous() throws DatabaseException;

    List<Seance> trouverParClasse(int idClasse) throws DatabaseException;

    List<Seance> trouverParEnseignant(int idEnseignant) throws DatabaseException;

    void modifier(Seance s) throws DatabaseException;

    void supprimer(int id) throws DatabaseException;
}