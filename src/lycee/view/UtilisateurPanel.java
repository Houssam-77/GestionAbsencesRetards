package lycee.view;

import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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
    private final JLabel compteur = new JLabel("0 utilisateur");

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
        Style.page(this);

        // ----- Formulaire dans une carte -----
        Style.champ(champNom, "Ex. : Alaoui", 170);
        Style.champ(champPrenom, "Ex. : Karim", 170);
        Style.champ(champLogin, "Ex. : k.alaoui", 170);
        Style.champ(champMotDePasse, "6 caractères minimum", 190);
        champMotDePasse.putClientProperty("JTextField.showRevealButton", true);
        Style.champ(champSpecialite, "Ex. : Mathématiques", 200);
        Style.liste(comboRole);
        Style.principal(boutonAjouter);
        Style.danger(boutonSupprimer);
        Style.secondaire(boutonVider);
        Style.taille(boutonAjouter, boutonSupprimer, boutonVider);

        JPanel ligne1 = Style.ligneChamps(
                Style.groupe("Nom", champNom),
                Style.groupe("Prénom", champPrenom),
                Style.groupe("Login", champLogin),
                Style.groupe("Mot de passe", champMotDePasse));

        JPanel droite = new JPanel(new BorderLayout());
        droite.setOpaque(false);
        droite.add(Style.ligneBoutons(boutonAjouter, boutonSupprimer, boutonVider), BorderLayout.SOUTH);

        JPanel ligne2 = new JPanel(new BorderLayout(12, 0));
        ligne2.setOpaque(false);
        ligne2.add(Style.ligneChamps(
                Style.groupe("Rôle", comboRole),
                Style.groupe("Spécialité (enseignant)", champSpecialite)), BorderLayout.WEST);
        ligne2.add(droite, BorderLayout.CENTER);

        JPanel carteFormulaire = Style.carte(new BorderLayout());
        carteFormulaire.add(Style.lignes(ligne1, ligne2), BorderLayout.CENTER);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(Style.entete("Utilisateurs", "Gérez les comptes : administrateurs, surveillants et enseignants"),
                BorderLayout.NORTH);
        haut.add(carteFormulaire, BorderLayout.CENTER);

        // ----- Tableau dans une carte -----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(haut, BorderLayout.NORTH);
        add(Style.carteListe("Liste des utilisateurs", compteur, table), BorderLayout.CENTER);

        // Le rôle est affiché en couleur
        Style.colorerColonne(table, 3, role -> {
            if (role.startsWith("ADMIN")) {
                return Style.BLEU_FONCE;
            }
            if (role.startsWith("SURV")) {
                return Style.VERT;
            }
            if (role.startsWith("ENSEIGN")) {
                return Style.ORANGE;
            }
            return null;
        });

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
        Style.compter(compteur, affiches.size(), "utilisateur", "utilisateurs");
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