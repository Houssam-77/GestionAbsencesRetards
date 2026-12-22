package lycee.dao;

import java.util.List;

import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Absence;

public interface AbsenceDAO {

    void ajouter(Absence a) throws DatabaseException, DoublonException;

    Absence trouverParId(int id) throws DatabaseException;    // null si introuvable

    // Utile pour les règles métier : existe-t-il déjà une absence pour ce couple ?
    Absence trouverParEleveEtSeance(int idEleve, int idSeance) throws DatabaseException;

    List<Absence> trouverTous() throws DatabaseException;

    List<Absence> trouverParEleve(int idEleve) throws DatabaseException;

    List<Absence> trouverParSeance(int idSeance) throws DatabaseException;

    void modifier(Absence a) throws DatabaseException, DoublonException;

    void supprimer(int id) throws DatabaseException;
}