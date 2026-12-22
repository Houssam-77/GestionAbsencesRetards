package lycee.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lycee.dao.EleveDAO;
import lycee.database.ConnexionBD;
import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Classe;
import lycee.model.Eleve;

public class EleveDAOImpl implements EleveDAO {

    private static final int ERREUR_DOUBLON = 1062;
    private static final int ERREUR_CLASSE_INEXISTANTE = 1452;

    // Jointure : on récupère l'élève ET les informations de sa classe en une seule requête
    private static final String SELECT_ELEVES =
            "SELECT e.id, e.nom, e.prenom, e.code_massar, e.date_naissance, e.id_classe, "
          + "c.nom AS classe_nom, c.niveau AS classe_niveau "
          + "FROM eleve e JOIN classe c ON e.id_classe = c.id ";

    @Override
    public void ajouter(Eleve e) throws DatabaseException, DoublonException {
        String sql = "INSERT INTO eleve (nom, prenom, code_massar, date_naissance, id_classe) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            remplir(ps, e);
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    e.setId(cles.getInt(1));
                }
            }
        } catch (SQLException ex) {
            gererErreurEcriture(ex, e, "l'ajout");
        }
    }

    @Override
    public Eleve trouverParId(int id) throws DatabaseException {
        String sql = SELECT_ELEVES + "WHERE e.id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construire(rs, new HashMap<>());
                }
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Erreur lors de la recherche de l'élève.", ex);
        }
        return null;
    }

    @Override
    public Eleve trouverParCodeMassar(String codeMassar) throws DatabaseException {
        String sql = SELECT_ELEVES + "WHERE e.code_massar = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, codeMassar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construire(rs, new HashMap<>());
                }
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Erreur lors de la recherche de l'élève.", ex);
        }
        return null;
    }

    @Override
    public List<Eleve> trouverTous() throws DatabaseException {
        String sql = SELECT_ELEVES + "ORDER BY e.nom, e.prenom";
        List<Eleve> liste = new ArrayList<>();
        Map<Integer, Classe> classes = new HashMap<>();   // une seule instance par classe
        try (Connection cnx = ConnexionBD.getConnexion();
             Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                liste.add(construire(rs, classes));
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Erreur lors de la lecture des élèves.", ex);
        }
        return liste;
    }

    @Override
    public List<Eleve> trouverParClasse(int idClasse) throws DatabaseException {
        String sql = SELECT_ELEVES + "WHERE e.id_classe = ? ORDER BY e.nom, e.prenom";
        List<Eleve> liste = new ArrayList<>();
        Map<Integer, Classe> classes = new HashMap<>();
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, idClasse);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construire(rs, classes));
                }
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Erreur lors de la lecture des élèves de la classe.", ex);
        }
        return liste;
    }

    @Override
    public void modifier(Eleve e) throws DatabaseException, DoublonException {
        String sql = "UPDATE eleve SET nom = ?, prenom = ?, code_massar = ?, "
                   + "date_naissance = ?, id_classe = ? WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            remplir(ps, e);
            ps.setInt(6, e.getId());
            ps.executeUpdate();

        } catch (SQLException ex) {
            gererErreurEcriture(ex, e, "la modification");
        }
    }

    @Override
    public void supprimer(int id) throws DatabaseException {
        String sql = "DELETE FROM eleve WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new DatabaseException("Erreur lors de la suppression de l'élève.", ex);
        }
    }

    // ----- Méthodes privées utilitaires -----

    private void remplir(PreparedStatement ps, Eleve e) throws SQLException {
        ps.setString(1, e.getNom());
        ps.setString(2, e.getPrenom());
        ps.setString(3, e.getCodeMassar());
        ps.setDate(4, Date.valueOf(e.getDateNaissance()));   // LocalDate -> java.sql.Date
        ps.setInt(5, e.getClasse().getId());
    }

    private void gererErreurEcriture(SQLException ex, Eleve e, String operation)
            throws DatabaseException, DoublonException {
        if (ex.getErrorCode() == ERREUR_DOUBLON) {
            throw new DoublonException("Le code Massar '" + e.getCodeMassar() + "' existe déjà.");
        }
        if (ex.getErrorCode() == ERREUR_CLASSE_INEXISTANTE) {
            throw new DatabaseException("La classe choisie n'existe pas.", ex);
        }
        throw new DatabaseException("Erreur lors de " + operation + " de l'élève.", ex);
    }

    // Transforme une ligne en Eleve. La Map évite de créer plusieurs objets Classe identiques.
    private Eleve construire(ResultSet rs, Map<Integer, Classe> classes) throws SQLException {
        int idClasse = rs.getInt("id_classe");
        Classe classe = classes.get(idClasse);
        if (classe == null) {
            classe = new Classe(idClasse, rs.getString("classe_nom"), rs.getString("classe_niveau"));
            classes.put(idClasse, classe);
        }
        return new Eleve(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("code_massar"),
                rs.getDate("date_naissance").toLocalDate(),   // java.sql.Date -> LocalDate
                classe);
    }
}
