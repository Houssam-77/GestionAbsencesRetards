package lycee.dao;

import java.util.List;

import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Retard;

public interface RetardDAO {

    void ajouter(Retard r) throws DatabaseException, DoublonException;

    Retard trouverParId(int id) throws DatabaseException;    // null si introuvable

    // Utile pour les règles métier : existe-t-il déjà un retard pour ce couple ?
    Retard trouverParEleveEtSeance(int idEleve, int idSeance) throws DatabaseException;

    List<Retard> trouverTous() throws DatabaseException;

    List<Retard> trouverParEleve(int idEleve) throws DatabaseException;

    List<Retard> trouverParSeance(int idSeance) throws DatabaseException;

    void modifier(Retard r) throws DatabaseException, DoublonException;

    void supprimer(int id) throws DatabaseException;
}