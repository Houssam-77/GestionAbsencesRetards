package lycee.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lycee.dao.SeanceDAO;
import lycee.database.ConnexionBD;
import lycee.exception.DatabaseException;
import lycee.model.Classe;
import lycee.model.Enseignant;
import lycee.model.Seance;

public class SeanceDAOImpl implements SeanceDAO {

    private static final int ERREUR_CLE_ETRANGERE_ENFANT = 1452; // classe ou enseignant inexistant
    private static final int ERREUR_CHECK_MARIADB = 4025;        // contrainte CHECK violée (MariaDB)
    private static final int ERREUR_CHECK_MYSQL = 3819;          // contrainte CHECK violée (MySQL)

    // Double jointure : séance + sa classe + son enseignant
    private static final String SELECT_SEANCES =
            "SELECT s.id, s.date_seance, s.heure_debut, s.heure_fin, s.matiere, "
          + "s.id_classe, s.id_enseignant, "
          + "c.nom AS classe_nom, c.niveau AS classe_niveau, "
          + "u.nom AS ens_nom, u.prenom AS ens_prenom, u.login AS ens_login, "
          + "u.mot_de_passe AS ens_mdp, u.specialite AS ens_specialite "
          + "FROM seance s "
          + "JOIN classe c ON s.id_classe = c.id "
          + "JOIN utilisateur u ON s.id_enseignant = u.id ";

    private static final String ORDRE = " ORDER BY s.date_seance, s.heure_debut";

    @Override
    public void ajouter(Seance s) throws DatabaseException {
        String sql = "INSERT INTO seance (date_seance, heure_debut, heure_fin, matiere, "
                   + "id_classe, id_enseignant) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            remplir(ps, s);
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    s.setId(cles.getInt(1));
                }
            }
        } catch (SQLException e) {
            gererErreurEcriture(e, "l'ajout");
        }
    }

    @Override
    public Seance trouverParId(int id) throws DatabaseException {
        List<Seance> resultat = lister(SELECT_SEANCES + "WHERE s.id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public List<Seance> trouverTous() throws DatabaseException {
        return lister(SELECT_SEANCES + ORDRE, null);
    }

    @Override
    public List<Seance> trouverParClasse(int idClasse) throws DatabaseException {
        return lister(SELECT_SEANCES + "WHERE s.id_classe = ?" + ORDRE, idClasse);
    }

    @Override
    public List<Seance> trouverParEnseignant(int idEnseignant) throws DatabaseException {
        return lister(SELECT_SEANCES + "WHERE s.id_enseignant = ?" + ORDRE, idEnseignant);
    }

    @Override
    public void modifier(Seance s) throws DatabaseException {
        String sql = "UPDATE seance SET date_seance = ?, heure_debut = ?, heure_fin = ?, "
                   + "matiere = ?, id_classe = ?, id_enseignant = ? WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            remplir(ps, s);
            ps.setInt(7, s.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            gererErreurEcriture(e, "la modification");
        }
    }

    @Override
    public void supprimer(int id) throws DatabaseException {
        String sql = "DELETE FROM seance WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la suppression de la séance.", e);
        }
    }

    // ----- Méthodes privées utilitaires -----

    // Exécute une requête SELECT (avec ou sans paramètre) et renvoie la liste des séances
    private List<Seance> lister(String sql, Integer parametre) throws DatabaseException {
        List<Seance> liste = new ArrayList<>();
        Map<Integer, Classe> classes = new HashMap<>();
        Map<Integer, Enseignant> enseignants = new HashMap<>();

        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            if (parametre != null) {
                ps.setInt(1, parametre);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construire(rs, classes, enseignants));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la lecture des séances.", e);
        }
        return liste;
    }

    private void remplir(PreparedStatement ps, Seance s) throws SQLException {
        ps.setDate(1, Date.valueOf(s.getDate()));
        ps.setTime(2, Time.valueOf(s.getHeureDebut()));   // LocalTime -> java.sql.Time
        ps.setTime(3, Time.valueOf(s.getHeureFin()));
        ps.setString(4, s.getMatiere());
        ps.setInt(5, s.getClasse().getId());
        ps.setInt(6, s.getEnseignant().getId());
    }

    private void gererErreurEcriture(SQLException e, String operation) throws DatabaseException {
        int code = e.getErrorCode();
        if (code == ERREUR_CLE_ETRANGERE_ENFANT) {
            throw new DatabaseException("La classe ou l'enseignant choisi n'existe pas.", e);
        }
        if (code == ERREUR_CHECK_MARIADB || code == ERREUR_CHECK_MYSQL) {
            throw new DatabaseException("L'heure de fin doit être postérieure à l'heure de début.", e);
        }
        throw new DatabaseException("Erreur lors de " + operation + " de la séance.", e);
    }

    private Seance construire(ResultSet rs, Map<Integer, Classe> classes,
                              Map<Integer, Enseignant> enseignants) throws SQLException {

        // Classe : une seule instance par identifiant
        int idClasse = rs.getInt("id_classe");
        Classe classe = classes.get(idClasse);
        if (classe == null) {
            classe = new Classe(idClasse, rs.getString("classe_nom"), rs.getString("classe_niveau"));
            classes.put(idClasse, classe);
        }

        // Enseignant : une seule instance par identifiant
        int idEnseignant = rs.getInt("id_enseignant");
        Enseignant enseignant = enseignants.get(idEnseignant);
        if (enseignant == null) {
            enseignant = new Enseignant(idEnseignant,
                    rs.getString("ens_nom"), rs.getString("ens_prenom"),
                    rs.getString("ens_login"), rs.getString("ens_mdp"),
                    rs.getString("ens_specialite"));
            enseignants.put(idEnseignant, enseignant);
        }

        return new Seance(
                rs.getInt("id"),
                rs.getDate("date_seance").toLocalDate(),
                rs.getTime("heure_debut").toLocalTime(),   // java.sql.Time -> LocalTime
                rs.getTime("heure_fin").toLocalTime(),
                rs.getString("matiere"),
                classe,
                enseignant);
    }
}