package lycee.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import javax.swing.table.DefaultTableModel;

public class HistoriquePanel extends JPanel {

    private final JLabel labelPortee = new JLabel(" ");
    private final JComboBox<String> comboType =
            new JComboBox<>(new String[] {"Tout", "Absences", "Retards"});
    private final JTextField champEleve = new JTextField(14);
    private final JButton boutonFiltrer = new JButton("Filtrer");
    private final JButton boutonReinitialiser = new JButton("Réinitialiser");

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"Type", "Date", "Élève", "Classe", "Matière", "Enseignant",
                          "Durée", "Justifié ?", "Motif"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    public HistoriquePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtres.add(new JLabel("Type :"));
        filtres.add(comboType);
        filtres.add(new JLabel("Élève (nom) :"));
        filtres.add(champEleve);
        filtres.add(boutonFiltrer);
        filtres.add(boutonReinitialiser);

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(labelPortee, BorderLayout.NORTH);
        haut.add(filtres, BorderLayout.CENTER);

        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);      // clic sur un en-tête = tri

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        boutonReinitialiser.addActionListener(e -> {
            comboType.setSelectedIndex(0);
            champEleve.setText("");
        });
    }

    // ----- Affichage -----

    public void afficherLignes(List<Object[]> lignes) {
        modele.setRowCount(0);
        for (Object[] ligne : lignes) {
            modele.addRow(ligne);
        }
    }

    public void afficherPortee(String texte) {
        labelPortee.setText(texte);
    }

    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    // ----- Lecture -----

    public String getTypeChoisi() {
        return String.valueOf(comboType.getSelectedItem());
    }

    public String getFiltreEleve() {
        return champEleve.getText();
    }

    // ----- Écouteurs -----

    public void ajouterEcouteurFiltrer(ActionListener l) {
        boutonFiltrer.addActionListener(l);
    }

    // Le bouton Réinitialiser vide d'abord les filtres (voir constructeur), puis recharge
    public void ajouterEcouteurReinitialiser(ActionListener l) {
        boutonReinitialiser.addActionListener(l);
    }

    public void ajouterEcouteurAffichage(Runnable action) {
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                action.run();
            }
        });
    }
}