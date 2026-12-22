package lycee.dao;

import java.util.List;

import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Eleve;

public interface EleveDAO {

    void ajouter(Eleve e) throws DatabaseException, DoublonException;

    Eleve trouverParId(int id) throws DatabaseException;                    // null si introuvable

    Eleve trouverParCodeMassar(String codeMassar) throws DatabaseException; // null si introuvable

    List<Eleve> trouverTous() throws DatabaseException;

    List<Eleve> trouverParClasse(int idClasse) throws DatabaseException;

    void modifier(Eleve e) throws DatabaseException, DoublonException;

    void supprimer(int id) throws DatabaseException;
}