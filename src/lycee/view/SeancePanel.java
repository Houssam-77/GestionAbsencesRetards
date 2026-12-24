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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import lycee.model.Classe;
import lycee.model.Seance;
import lycee.model.Utilisateur;

public class SeancePanel extends JPanel {

    private final JTextField champDate = new JTextField(9);
    private final JTextField champDebut = new JTextField(5);
    private final JTextField champFin = new JTextField(5);
    private final JTextField champMatiere = new JTextField(12);
    private final JComboBox<Classe> comboClasse = new JComboBox<>();
    private final JComboBox<Utilisateur> comboEnseignant = new JComboBox<>();

    private final JButton boutonAjouter = new JButton("Ajouter");
    private final JButton boutonModifier = new JButton("Modifier");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonVider = new JButton("Vider");
    private final JLabel compteur = new JLabel("0 séance");

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"ID", "Date", "Début", "Fin", "Matière", "Classe", "Enseignant"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    // Les séances affichées, dans le même ordre que les lignes du tableau
    private List<Seance> affichees = new ArrayList<>();

    public SeancePanel() {
        Style.page(this);

        // ----- Formulaire dans une carte -----
        Style.champ(champDate, "AAAA-MM-JJ", 140);
        Style.champ(champDebut, "HH:MM", 90);
        Style.champ(champFin, "HH:MM", 90);
        Style.champ(champMatiere, "Ex. : Mathématiques", 200);
        Style.liste(comboClasse);
        Style.liste(comboEnseignant);
        Style.principal(boutonAjouter);
        Style.danger(boutonSupprimer);
        Style.secondaire(boutonModifier, boutonVider);
        Style.taille(boutonAjouter, boutonModifier, boutonSupprimer, boutonVider);

        JPanel ligne1 = Style.ligneChamps(
                Style.groupe("Date", champDate),
                Style.groupe("Début", champDebut),
                Style.groupe("Fin", champFin),
                Style.groupe("Matière", champMatiere));

        JPanel droite = new JPanel(new BorderLayout());
        droite.setOpaque(false);
        droite.add(Style.ligneBoutons(boutonAjouter, boutonModifier, boutonSupprimer, boutonVider),
                BorderLayout.SOUTH);

        JPanel ligne2 = new JPanel(new BorderLayout(12, 0));
        ligne2.setOpaque(false);
        ligne2.add(Style.ligneChamps(
                Style.groupe("Classe", comboClasse),
                Style.groupe("Enseignant", comboEnseignant)), BorderLayout.WEST);
        ligne2.add(droite, BorderLayout.CENTER);

        JPanel carteFormulaire = Style.carte(new BorderLayout());
        carteFormulaire.add(Style.lignes(ligne1, ligne2), BorderLayout.CENTER);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(Style.entete("Séances", "Planifiez les cours : date, horaires, classe et enseignant"),
                BorderLayout.NORTH);
        haut.add(carteFormulaire, BorderLayout.CENTER);

        // ----- Tableau dans une carte -----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(haut, BorderLayout.NORTH);
        add(Style.carteListe("Liste des séances", compteur, table), BorderLayout.CENTER);

        // Clic sur une ligne : le formulaire se remplit (comportement purement visuel)
        table.getSelectionModel().addListSelectionListener(e -> {
            int ligne = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && ligne >= 0 && ligne < affichees.size()) {
                Seance s = affichees.get(ligne);
                champDate.setText(String.valueOf(s.getDate()));
                champDebut.setText(String.valueOf(s.getHeureDebut()));
                champFin.setText(String.valueOf(s.getHeureFin()));
                champMatiere.setText(s.getMatiere());
                selectionnerClasse(s.getClasse().getId());
                selectionnerEnseignant(s.getEnseignant().getId());
            }
        });

        boutonVider.addActionListener(e -> viderFormulaire());
    }

    // ----- Affichage -----

    public void afficherClasses(List<Classe> classes) {
        comboClasse.removeAllItems();
        for (Classe c : classes) {
            comboClasse.addItem(c);
        }
    }

    public void afficherEnseignants(List<Utilisateur> enseignants) {
        comboEnseignant.removeAllItems();
        for (Utilisateur u : enseignants) {
            comboEnseignant.addItem(u);
        }
    }

    public void afficherSeances(List<Seance> seances) {
        affichees = new ArrayList<>(seances);
        modele.setRowCount(0);
        for (Seance s : affichees) {
            modele.addRow(new Object[] {
                    s.getId(), s.getDate(), s.getHeureDebut(), s.getHeureFin(), s.getMatiere(),
                    s.getClasse().getNom(), s.getEnseignant().getNomComplet()});
        }
        Style.compter(compteur, affichees.size(), "séance", "séances");
    }

    private void selectionnerClasse(int id) {
        for (int i = 0; i < comboClasse.getItemCount(); i++) {
            if (comboClasse.getItemAt(i).getId() == id) {
                comboClasse.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectionnerEnseignant(int id) {
        for (int i = 0; i < comboEnseignant.getItemCount(); i++) {
            if (comboEnseignant.getItemAt(i).getId() == id) {
                comboEnseignant.setSelectedIndex(i);
                return;
            }
        }
    }

    // ----- Lecture du formulaire -----

    public String getDate() {
        return champDate.getText();
    }

    public String getHeureDebut() {
        return champDebut.getText();
    }

    public String getHeureFin() {
        return champFin.getText();
    }

    public String getMatiere() {
        return champMatiere.getText();
    }

    // -1 si rien n'est choisi
    public int getIdClasseChoisie() {
        Classe c = (Classe) comboClasse.getSelectedItem();
        return (c == null) ? -1 : c.getId();
    }

    public int getIdEnseignantChoisi() {
        Utilisateur u = (Utilisateur) comboEnseignant.getSelectedItem();
        return (u == null) ? -1 : u.getId();
    }

    public int getIdSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0 || ligne >= affichees.size()) {
            return -1;
        }
        return affichees.get(ligne).getId();
    }

    public void viderFormulaire() {
        champDate.setText("");
        champDebut.setText("");
        champFin.setText("");
        champMatiere.setText("");
        table.clearSelection();
    }

    // ----- Messages -----

    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmer(String question) {
        int reponse = JOptionPane.showConfirmDialog(this, question, "Confirmation",
                JOptionPane.YES_NO_OPTION);
        return reponse == JOptionPane.YES_OPTION;
    }

    // ----- Écouteurs -----

    public void ajouterEcouteurAjouter(ActionListener l) {
        boutonAjouter.addActionListener(l);
    }

    public void ajouterEcouteurModifier(ActionListener l) {
        boutonModifier.addActionListener(l);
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