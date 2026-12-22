package lycee.dao;

import java.util.List;

import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Classe;

public interface ClasseDAO {

    void ajouter(Classe c) throws DatabaseException, DoublonException;

    Classe trouverParId(int id) throws DatabaseException;      // null si introuvable

    List<Classe> trouverTous() throws DatabaseException;

    void modifier(Classe c) throws DatabaseException, DoublonException;

    void supprimer(int id) throws DatabaseException;
}