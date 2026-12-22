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

import lycee.dao.AbsenceDAO;
import lycee.dao.EleveDAO;
import lycee.dao.SeanceDAO;
import lycee.database.ConnexionBD;
import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.model.Absence;
import lycee.model.Eleve;
import lycee.model.Seance;
import lycee.model.StatutJustification;

public class AbsenceDAOImpl implements AbsenceDAO {

    private static final int ERREUR_DOUBLON = 1062;
    private static final int ERREUR_CLE_ETRANGERE_ENFANT = 1452;   // élève ou séance inexistant

    private static final String SELECT_ABSENCES = "SELECT * FROM absence ";
    private static final String ORDRE = " ORDER BY date_enregistrement, id";

    // Un DAO peut s'appuyer sur d'autres DAO
    private final EleveDAO eleveDao = new EleveDAOImpl();
    private final SeanceDAO seanceDao = new SeanceDAOImpl();

    @Override
    public void ajouter(Absence a) throws DatabaseException, DoublonException {
        String sql = "INSERT INTO absence (id_eleve, id_seance, date_enregistrement, statut, motif) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            remplir(ps, a);
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    a.setId(cles.getInt(1));
                }
            }
        } catch (SQLException e) {
            gererErreurEcriture(e, "l'ajout");
        }
    }

    @Override
    public Absence trouverParId(int id) throws DatabaseException {
        List<Absence> resultat = lister(SELECT_ABSENCES + "WHERE id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public Absence trouverParEleveEtSeance(int idEleve, int idSeance) throws DatabaseException {
        List<Absence> resultat = lister(SELECT_ABSENCES + "WHERE id_eleve = ? AND id_seance = ?",
                idEleve, idSeance);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public List<Absence> trouverTous() throws DatabaseException {
        return lister(SELECT_ABSENCES + ORDRE);
    }

    @Override
    public List<Absence> trouverParEleve(int idEleve) throws DatabaseException {
        return lister(SELECT_ABSENCES + "WHERE id_eleve = ?" + ORDRE, idEleve);
    }

    @Override
    public List<Absence> trouverParSeance(int idSeance) throws DatabaseException {
        return lister(SELECT_ABSENCES + "WHERE id_seance = ?" + ORDRE, idSeance);
    }

    @Override
    public void modifier(Absence a) throws DatabaseException, DoublonException {
        String sql = "UPDATE absence SET id_eleve = ?, id_seance = ?, date_enregistrement = ?, "
                   + "statut = ?, motif = ? WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            remplir(ps, a);
            ps.setInt(6, a.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            gererErreurEcriture(e, "la modification");
        }
    }

    @Override
    public void supprimer(int id) throws DatabaseException {
        String sql = "DELETE FROM absence WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la suppression de l'absence.", e);
        }
    }

    // ----- Méthodes privées utilitaires -----

    // Exécute un SELECT avec 0, 1 ou 2 paramètres entiers ("int..." = nombre variable)
    private List<Absence> lister(String sql, int... parametres) throws DatabaseException {
        List<Absence> liste = new ArrayList<>();
        Map<Integer, Eleve> eleves = new HashMap<>();
        Map<Integer, Seance> seances = new HashMap<>();

        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            for (int i = 0; i < parametres.length; i++) {
                ps.setInt(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construire(rs, eleves, seances));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la lecture des absences.", e);
        }
        return liste;
    }

    private void remplir(PreparedStatement ps, Absence a) throws SQLException {
        ps.setInt(1, a.getEleve().getId());
        ps.setInt(2, a.getSeance().getId());
        ps.setDate(3, Date.valueOf(a.getDateEnregistrement()));
        ps.setString(4, a.getStatut().name());      // JUSTIFIEE ou NON_JUSTIFIEE
        ps.setString(5, a.getMotif());              // peut être null
    }

    private void gererErreurEcriture(SQLException e, String operation)
            throws DatabaseException, DoublonException {
        int code = e.getErrorCode();
        if (code == ERREUR_DOUBLON) {
            throw new DoublonException(
                    "Une absence est déjà enregistrée pour cet élève et cette séance.");
        }
        if (code == ERREUR_CLE_ETRANGERE_ENFANT) {
            throw new DatabaseException("L'élève ou la séance choisi n'existe pas.", e);
        }
        throw new DatabaseException("Erreur lors de " + operation + " de l'absence.", e);
    }

    private Absence construire(ResultSet rs, Map<Integer, Eleve> eleves,
                               Map<Integer, Seance> seances) throws SQLException, DatabaseException {

        int idEleve = rs.getInt("id_eleve");
        Eleve eleve = eleves.get(idEleve);
        if (eleve == null) {
            eleve = eleveDao.trouverParId(idEleve);
            eleves.put(idEleve, eleve);
        }

        int idSeance = rs.getInt("id_seance");
        Seance seance = seances.get(idSeance);
        if (seance == null) {
            seance = seanceDao.trouverParId(idSeance);
            seances.put(idSeance, seance);
        }

        Absence a = new Absence(rs.getInt("id"), eleve, seance);
        a.setDateEnregistrement(rs.getDate("date_enregistrement").toLocalDate());
        a.setStatut(StatutJustification.valueOf(rs.getString("statut")));   // texte -> énumération
        a.setMotif(rs.getString("motif"));
        return a;
    }
}