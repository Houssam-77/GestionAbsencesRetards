package lycee.dao;

import java.util.List;

import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Utilisateur;

public interface UtilisateurDAO {

    void ajouter(Utilisateur u) throws DatabaseException, DoublonException;

    Utilisateur trouverParId(int id) throws DatabaseException;     // null si introuvable

    Utilisateur trouverParLogin(String login) throws DatabaseException;   // null si introuvable

    List<Utilisateur> trouverTous() throws DatabaseException;

    void modifier(Utilisateur u) throws DatabaseException, DoublonException;

    void supprimer(int id) throws DatabaseException;
}