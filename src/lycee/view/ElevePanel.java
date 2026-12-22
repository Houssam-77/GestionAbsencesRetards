package lycee.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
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
import lycee.model.Eleve;

public class ElevePanel extends JPanel {

    private final JTextField champNom = new JTextField(12);
    private final JTextField champPrenom = new JTextField(12);
    private final JTextField champMassar = new JTextField(12);
    private final JTextField champDate = new JTextField(10);
    private final JComboBox<Classe> comboClasse = new JComboBox<>();

    private final JButton boutonAjouter = new JButton("Ajouter");
    private final JButton boutonModifier = new JButton("Modifier");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonVider = new JButton("Vider");

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"ID", "Nom", "Prénom", "Code Massar", "Date de naissance", "Classe"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    public ElevePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne1.add(new JLabel("Nom :"));
        ligne1.add(champNom);
        ligne1.add(new JLabel("Prénom :"));
        ligne1.add(champPrenom);
        ligne1.add(new JLabel("Code Massar :"));
        ligne1.add(champMassar);

        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligne2.add(new JLabel("Naissance (AAAA-MM-JJ) :"));
        ligne2.add(champDate);
        ligne2.add(new JLabel("Classe :"));
        ligne2.add(comboClasse);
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
            if (!e.getValueIsAdjusting() && ligne >= 0) {
                champNom.setText(String.valueOf(modele.getValueAt(ligne, 1)));
                champPrenom.setText(String.valueOf(modele.getValueAt(ligne, 2)));
                champMassar.setText(String.valueOf(modele.getValueAt(ligne, 3)));
                champDate.setText(String.valueOf(modele.getValueAt(ligne, 4)));
                selectionnerClasseParNom(String.valueOf(modele.getValueAt(ligne, 5)));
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

    public void afficherEleves(List<Eleve> eleves) {
        modele.setRowCount(0);
        for (Eleve e : eleves) {
            modele.addRow(new Object[] {
                    e.getId(), e.getNom(), e.getPrenom(), e.getCodeMassar(),
                    e.getDateNaissance(), e.getClasse().getNom()});
        }
    }

    private void selectionnerClasseParNom(String nom) {
        for (int i = 0; i < comboClasse.getItemCount(); i++) {
            if (comboClasse.getItemAt(i).getNom().equals(nom)) {
                comboClasse.setSelectedIndex(i);
                return;
            }
        }
    }

    // ----- Lecture du formulaire -----

    public String getNom() {
        return champNom.getText();
    }

    public String getPrenom() {
        return champPrenom.getText();
    }

    public String getCodeMassar() {
        return champMassar.getText();
    }

    public String getDateNaissance() {
        return champDate.getText();
    }

    // -1 si aucune classe n'est choisie
    public int getIdClasseChoisie() {
        Classe c = (Classe) comboClasse.getSelectedItem();
        return (c == null) ? -1 : c.getId();
    }

    public int getIdSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            return -1;
        }
        return (Integer) modele.getValueAt(ligne, 0);
    }

    public String getNomCompletSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            return "";
        }
        return modele.getValueAt(ligne, 2) + " " + modele.getValueAt(ligne, 1);
    }

    public void viderFormulaire() {
        champNom.setText("");
        champPrenom.setText("");
        champMassar.setText("");
        champDate.setText("");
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

    // Appelé chaque fois que l'onglet devient visible (pour recharger les données)
    public void ajouterEcouteurAffichage(Runnable action) {
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                action.run();
            }
        });
    }
}