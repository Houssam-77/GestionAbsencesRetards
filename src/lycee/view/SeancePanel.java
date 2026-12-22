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
import javax.swing.JScrollPane;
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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne1.add(new JLabel("Date (AAAA-MM-JJ) :"));
        ligne1.add(champDate);
        ligne1.add(new JLabel("Début (HH:MM) :"));
        ligne1.add(champDebut);
        ligne1.add(new JLabel("Fin (HH:MM) :"));
        ligne1.add(champFin);
        ligne1.add(new JLabel("Matière :"));
        ligne1.add(champMatiere);

        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne2.add(new JLabel("Classe :"));
        ligne2.add(comboClasse);
        ligne2.add(new JLabel("Enseignant :"));
        ligne2.add(comboEnseignant);
        ligne2.add(boutonAjouter);
        ligne2.add(boutonModifier);
        ligne2.add(boutonSupprimer);
        ligne2.add(boutonVider);

        JPanel formulaire = new JPanel(new GridLayout(2, 1));
        formulaire.add(ligne1);
        formulaire.add(ligne2);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        add(formulaire, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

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