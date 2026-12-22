package lycee.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import lycee.model.Utilisateur;

public class UtilisateurPanel extends JPanel {

    private final JTextField champNom = new JTextField(10);
    private final JTextField champPrenom = new JTextField(10);
    private final JTextField champLogin = new JTextField(10);
    private final JPasswordField champMotDePasse = new JPasswordField(10);
    private final JComboBox<String> comboRole =
            new JComboBox<>(new String[] {"SURVEILLANT", "ENSEIGNANT", "ADMINISTRATEUR"});
    private final JTextField champSpecialite = new JTextField(12);

    private final JButton boutonAjouter = new JButton("Ajouter");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonVider = new JButton("Vider");

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"ID", "Nom complet", "Login", "Rôle", "Spécialité"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    // Utilisateurs affichés, dans le même ordre que les lignes du tableau
    private List<Utilisateur> affiches = new ArrayList<>();

    public UtilisateurPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne1.add(new JLabel("Nom :"));
        ligne1.add(champNom);
        ligne1.add(new JLabel("Prénom :"));
        ligne1.add(champPrenom);
        ligne1.add(new JLabel("Login :"));
        ligne1.add(champLogin);
        ligne1.add(new JLabel("Mot de passe :"));
        ligne1.add(champMotDePasse);

        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne2.add(new JLabel("Rôle :"));
        ligne2.add(comboRole);
        ligne2.add(new JLabel("Spécialité (enseignant) :"));
        ligne2.add(champSpecialite);
        ligne2.add(boutonAjouter);
        ligne2.add(boutonSupprimer);
        ligne2.add(boutonVider);

        JPanel formulaire = new JPanel(new GridLayout(2, 1));
        formulaire.add(ligne1);
        formulaire.add(ligne2);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        add(formulaire, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // La spécialité n'a de sens que pour un enseignant (comportement purement visuel)
        comboRole.addActionListener(e -> {
            boolean enseignant = "ENSEIGNANT".equals(comboRole.getSelectedItem());
            champSpecialite.setEnabled(enseignant);
            if (!enseignant) {
                champSpecialite.setText("");
            }
        });
        champSpecialite.setEnabled(false);          // le premier rôle (SURVEILLANT) n'en a pas

        boutonVider.addActionListener(e -> viderFormulaire());
    }

    // ----- Affichage -----

    public void afficherUtilisateurs(List<Utilisateur> utilisateurs) {
        affiches = new ArrayList<>(utilisateurs);
        modele.setRowCount(0);
        for (Utilisateur u : affiches) {
            String specialite = (u.getSpecialite() == null) ? "" : u.getSpecialite();
            modele.addRow(new Object[] {
                    u.getId(), u.getNomComplet(), u.getLogin(), u.getRole(), specialite});
        }
    }

    public void viderFormulaire() {
        champNom.setText("");
        champPrenom.setText("");
        champLogin.setText("");
        champMotDePasse.setText("");
        champSpecialite.setText("");
        comboRole.setSelectedIndex(0);
        table.clearSelection();
    }

    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmer(String question) {
        int reponse = JOptionPane.showConfirmDialog(this, question, "Confirmation",
                JOptionPane.YES_NO_OPTION);
        return reponse == JOptionPane.YES_OPTION;
    }

    // ----- Lecture -----

    public String getNom() {
        return champNom.getText();
    }

    public String getPrenom() {
        return champPrenom.getText();
    }

    public String getLogin() {
        return champLogin.getText();
    }

    public String getMotDePasse() {
        return new String(champMotDePasse.getPassword());
    }

    public String getRole() {
        return String.valueOf(comboRole.getSelectedItem());
    }

    public String getSpecialite() {
        return champSpecialite.getText();
    }

    public int getIdSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0 || ligne >= affiches.size()) {
            return -1;
        }
        return affiches.get(ligne).getId();
    }

    public String getNomSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0 || ligne >= affiches.size()) {
            return "";
        }
        return affiches.get(ligne).getNomComplet();
    }

    // ----- Écouteurs -----

    public void ajouterEcouteurAjouter(ActionListener l) {
        boutonAjouter.addActionListener(l);
    }

    public void ajouterEcouteurSupprimer(ActionListener l) {
        boutonSupprimer.addActionListener(l);
    }

    public void ajouterEcouteurAffichage(Runnable action) {
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                action.run();
            }
        });
    }
}