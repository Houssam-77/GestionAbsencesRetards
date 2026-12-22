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
import lycee.dao.RetardDAO;
import lycee.dao.SeanceDAO;
import lycee.database.ConnexionBD;
import lycee.exception.DatabaseException;
import lycee.exception.DoublonException;
import lycee.exception.DureeRetardInvalideException;
import lycee.model.Eleve;
import lycee.model.Retard;
import lycee.model.Seance;
import lycee.model.StatutJustification;

public class RetardDAOImpl implements RetardDAO {

    private static final int ERREUR_DOUBLON = 1062;
    private static final int ERREUR_CLE_ETRANGERE_ENFANT = 1452;
    private static final int ERREUR_CHECK_MARIADB = 4025;
    private static final int ERREUR_CHECK_MYSQL = 3819;

    private static final String SELECT_RETARDS = "SELECT * FROM retard ";
    private static final String ORDRE = " ORDER BY date_enregistrement, id";

    private final EleveDAO eleveDao = new EleveDAOImpl();
    private final SeanceDAO seanceDao = new SeanceDAOImpl();

    @Override
    public void ajouter(Retard r) throws DatabaseException, DoublonException {
        String sql = "INSERT INTO retard (id_eleve, id_seance, duree_minutes, "
                   + "date_enregistrement, statut, motif) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            remplir(ps, r);
            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    r.setId(cles.getInt(1));
                }
            }
        } catch (SQLException e) {
            gererErreurEcriture(e, "l'ajout");
        }
    }

    @Override
    public Retard trouverParId(int id) throws DatabaseException {
        List<Retard> resultat = lister(SELECT_RETARDS + "WHERE id = ?", id);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public Retard trouverParEleveEtSeance(int idEleve, int idSeance) throws DatabaseException {
        List<Retard> resultat = lister(SELECT_RETARDS + "WHERE id_eleve = ? AND id_seance = ?",
                idEleve, idSeance);
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    @Override
    public List<Retard> trouverTous() throws DatabaseException {
        return lister(SELECT_RETARDS + ORDRE);
    }

    @Override
    public List<Retard> trouverParEleve(int idEleve) throws DatabaseException {
        return lister(SELECT_RETARDS + "WHERE id_eleve = ?" + ORDRE, idEleve);
    }

    @Override
    public List<Retard> trouverParSeance(int idSeance) throws DatabaseException {
        return lister(SELECT_RETARDS + "WHERE id_seance = ?" + ORDRE, idSeance);
    }

    @Override
    public void modifier(Retard r) throws DatabaseException, DoublonException {
        String sql = "UPDATE retard SET id_eleve = ?, id_seance = ?, duree_minutes = ?, "
                   + "date_enregistrement = ?, statut = ?, motif = ? WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            remplir(ps, r);
            ps.setInt(7, r.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            gererErreurEcriture(e, "la modification");
        }
    }

    @Override
    public void supprimer(int id) throws DatabaseException {
        String sql = "DELETE FROM retard WHERE id = ?";
        try (Connection cnx = ConnexionBD.getConnexion();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Erreur lors de la suppression du retard.", e);
        }
    }

    // ----- Méthodes privées utilitaires -----

    private List<Retard> lister(String sql, int... parametres) throws DatabaseException {
        List<Retard> liste = new ArrayList<>();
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
            throw new DatabaseException("Erreur lors de la lecture des retards.", e);
        }
        return liste;
    }

    private void remplir(PreparedStatement ps, Retard r) throws SQLException {
        ps.setInt(1, r.getEleve().getId());
        ps.setInt(2, r.getSeance().getId());
        ps.setInt(3, r.getDureeMinutes());
        ps.setDate(4, Date.valueOf(r.getDateEnregistrement()));
        ps.setString(5, r.getStatut().name());
        ps.setString(6, r.getMotif());
    }

    private void gererErreurEcriture(SQLException e, String operation)
            throws DatabaseException, DoublonException {
        int code = e.getErrorCode();
        if (code == ERREUR_DOUBLON) {
            throw new DoublonException(
                    "Un retard est déjà enregistré pour cet élève et cette séance.");
        }
        if (code == ERREUR_CLE_ETRANGERE_ENFANT) {
            throw new DatabaseException("L'élève ou la séance choisi n'existe pas.", e);
        }
        if (code == ERREUR_CHECK_MARIADB || code == ERREUR_CHECK_MYSQL) {
            throw new DatabaseException("La durée du retard doit être strictement positive.", e);
        }
        throw new DatabaseException("Erreur lors de " + operation + " du retard.", e);
    }

    private Retard construire(ResultSet rs, Map<Integer, Eleve> eleves,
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

        try {
            Retard r = new Retard(rs.getInt("id"), eleve, seance, rs.getInt("duree_minutes"));
            r.setDateEnregistrement(rs.getDate("date_enregistrement").toLocalDate());
            r.setStatut(StatutJustification.valueOf(rs.getString("statut")));
            r.setMotif(rs.getString("motif"));
            return r;
        } catch (DureeRetardInvalideException e) {
            throw new DatabaseException("Donnée incorrecte en base : durée de retard invalide.", e);
        }
    }
}