package lycee.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class StatistiquePanel extends JPanel {

    private final JLabel labelAbsences = creerCarte();
    private final JLabel labelRetards = creerCarte();
    private final JLabel labelJustifiees = creerCarte();
    private final JLabel labelMoyenne = creerCarte();
    private final JButton boutonActualiser = new JButton("Actualiser");

    private final DefaultTableModel modeleClasses =
            creerModele(new String[] {"Classe", "Absences", "Retards"});
    private final DefaultTableModel modeleEleves =
            creerModele(new String[] {"Élève [classe]", "Absences"});

    public StatistiquePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel cartes = new JPanel(new GridLayout(1, 4, 10, 10));
        cartes.add(labelAbsences);
        cartes.add(labelRetards);
        cartes.add(labelJustifiees);
        cartes.add(labelMoyenne);

        JPanel haut = new JPanel(new BorderLayout(10, 10));
        haut.add(cartes, BorderLayout.CENTER);
        haut.add(boutonActualiser, BorderLayout.EAST);

        JPanel centre = new JPanel(new GridLayout(1, 2, 12, 12));
        centre.add(creerTableau("Absences et retards par classe", modeleClasses));
        centre.add(creerTableau("Top 5 des élèves les plus absents", modeleEleves));

        add(haut, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
    }

    private static JLabel creerCarte() {
        JLabel carte = new JLabel(" ", SwingConstants.CENTER);
        carte.setFont(carte.getFont().deriveFont(Font.BOLD, 14f));
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(14, 10, 14, 10)));
        return carte;
    }

    private static DefaultTableModel creerModele(String[] colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    private static JScrollPane creerTableau(String titre, DefaultTableModel modele) {
        JTable table = new JTable(modele);
        table.setRowHeight(24);
        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(BorderFactory.createTitledBorder(titre));
        return defilement;
    }

    // ----- Affichage -----

    public void afficherResume(int totalAbsences, int totalRetards,
                               double pourcentageJustifiees, double dureeMoyenne) {
        labelAbsences.setText("Absences : " + totalAbsences);
        labelRetards.setText("Retards : " + totalRetards);
        labelJustifiees.setText(String.format("Absences justifiées : %.1f %%", pourcentageJustifiees));
        labelMoyenne.setText(String.format("Retard moyen : %.1f min", dureeMoyenne));
    }

    public void afficherParClasse(Map<String, Integer> absences, Map<String, Integer> retards) {
        modeleClasses.setRowCount(0);
        for (String classe : absences.keySet()) {
            modeleClasses.addRow(new Object[] {
                    classe, absences.get(classe), retards.getOrDefault(classe, 0)});
        }
    }

    public void afficherTopEleves(List<Map.Entry<String, Integer>> top) {
        modeleEleves.setRowCount(0);
        for (Map.Entry<String, Integer> entree : top) {
            modeleEleves.addRow(new Object[] {entree.getKey(), entree.getValue()});
        }
    }

    public void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    // ----- Écouteurs -----

    public void ajouterEcouteurActualiser(ActionListener l) {
        boutonActualiser.addActionListener(l);
    }

    public void ajouterEcouteurAffichage(Runnable action) {
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                action.run();
            }
        });
    }
}