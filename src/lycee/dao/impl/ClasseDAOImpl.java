package lycee.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import lycee.dao.ClasseDAO;
import lycee.database.ConnexionBD;
import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Classe;

public class ClasseDAOImpl implements ClasseDAO {

    private static final int ERREUR_DOUBLON = 1062;
    private static final int ERREUR_CLE_ETRANGERE = 1451;

    @Override
    public void ajouter(Classe c) throws DatabaseException, DoublonException {
        String sql = "INSERT INTO classe (nom, niveau) VALUES (?, ?)";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNom());
            ps.setString(2, c.getNiveau());
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    c.setId(cles.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERREUR_DOUBLON) {
                throw new DoublonException("Une classe nommée '" + c.getNom() + "' existe déjà.");
            }
            throw new DatabaseException("Erreur lors de l'ajout de la classe.", e);
        }
    }

    @Override
    public Classe trouverParId(int id) throws DatabaseException {
        String sql = "SELECT * FROM classe WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construire(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la recherche de la classe.", e);
        }
        return null;
    }

    @Override
    public List<Classe> trouverTous() throws DatabaseException {
        List<Classe> liste = new ArrayList<>();
        String sql = "SELECT * FROM classe ORDER BY id";
        try (Connection cnx = ConnexionBD.getConnexion();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                liste.add(construire(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la lecture des classes.", e);
        }
        return liste;
    }

    @Override
    public void modifier(Classe c) throws DatabaseException, DoublonException {
        String sql = "UPDATE classe SET nom = ?, niveau = ? WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, c.getNom());
            ps.setString(2, c.getNiveau());
            ps.setInt(3, c.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == ERREUR_DOUBLON) {
                throw new DoublonException("Une classe nommée '" + c.getNom() + "' existe déjà.");
            }
            throw new DatabaseException("Erreur lors de la modification de la classe.", e);
        }
    }

    @Override
    public void supprimer(int id) throws DatabaseException {
        String sql = "DELETE FROM classe WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == ERREUR_CLE_ETRANGERE) {
                throw new DatabaseException(
                        "Impossible de supprimer cette classe : elle contient encore des élèves.", e);
            }
            throw new DatabaseException("Erreur lors de la suppression de la classe.", e);
        }
    }

    private Classe construire(ResultSet rs) throws SQLException {
        return new Classe(rs.getInt("id"), rs.getString("nom"), rs.getString("niveau"));
    }
}