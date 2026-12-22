package lycee.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import lycee.dao.UtilisateurDAO;
import lycee.database.ConnexionBD;
import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Administrateur;
import lycee.model.Enseignant;
import lycee.model.Surveillant;
import lycee.model.Utilisateur;

public class UtilisateurDAOImpl implements UtilisateurDAO {

    // Codes d'erreur MySQL
    private static final int ERREUR_DOUBLON = 1062;        // valeur UNIQUE déjà présente
    private static final int ERREUR_CLE_ETRANGERE = 1451;  // ligne encore utilisée ailleurs

    @Override
    public void ajouter(Utilisateur u) throws DatabaseException, DoublonException {
        String sql = "INSERT INTO utilisateur (nom, prenom, login, mot_de_passe, role, specialite) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            remplir(ps, u);
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    u.setId(cles.getInt(1));      // récupère l'id créé par MySQL
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERREUR_DOUBLON) {
                throw new DoublonException("Le login '" + u.getLogin() + "' existe déjà.");
            }
            throw new DatabaseException("Erreur lors de l'ajout de l'utilisateur.", e);
        }
    }

    @Override
    public Utilisateur trouverParId(int id) throws DatabaseException {
        String sql = "SELECT * FROM utilisateur WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construire(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la recherche de l'utilisateur.", e);
        }
        return null;
    }

    @Override
    public Utilisateur trouverParLogin(String login) throws DatabaseException {
        String sql = "SELECT * FROM utilisateur WHERE login = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construire(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la recherche de l'utilisateur.", e);
        }
        return null;
    }

    @Override
    public List<Utilisateur> trouverTous() throws DatabaseException {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur ORDER BY id";
        try (Connection cnx = ConnexionBD.getConnexion();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la lecture des utilisateurs.", e);
        }
        return liste;
    }

    @Override
    public void modifier(Utilisateur u) throws DatabaseException, DoublonException {
        String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, login = ?, "
                   + "mot_de_passe = ?, role = ?, specialite = ? WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            remplir(ps, u);
            ps.setInt(7, u.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == ERREUR_DOUBLON) {
                throw new DoublonException("Le login '" + u.getLogin() + "' existe déjà.");
            }
            throw new DatabaseException("Erreur lors de la modification de l'utilisateur.", e);
        }
    }

    @Override
    public void supprimer(int id) throws DatabaseException {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == ERREUR_CLE_ETRANGERE) {
                throw new DatabaseException("Impossible de supprimer cet utilisateur : "
                        + "il est lié à d'autres données (par exemple des séances).", e);
            }
            throw new DatabaseException("Erreur lors de la suppression de l'utilisateur.", e);
        }
    }

    // ----- Méthodes privées utilitaires -----

    // Remplit les 6 premiers "?" d'une requête INSERT ou UPDATE
    private void remplir(PreparedStatement ps, Utilisateur u) throws SQLException {
        ps.setString(1, u.getNom());
        ps.setString(2, u.getPrenom());
        ps.setString(3, u.getLogin());
        ps.setString(4, u.getMotDePasse());
        ps.setString(5, u.getRole());
        ps.setString(6, u.getSpecialite());   // null pour admin et surveillant
    }

    // Transforme une ligne de la base en objet Java du bon type, selon le rôle
    private Utilisateur construire(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String login = rs.getString("login");
        String motDePasse = rs.getString("mot_de_passe");
        String role = rs.getString("role");

        switch (role) {
            case "ADMINISTRATEUR":
                return new Administrateur(id, nom, prenom, login, motDePasse);
            case "SURVEILLANT":
                return new Surveillant(id, nom, prenom, login, motDePasse);
            case "ENSEIGNANT":
                return new Enseignant(id, nom, prenom, login, motDePasse, rs.getString("specialite"));
            default:
                throw new SQLException("Rôle inconnu : " + role);
        }
    }
}