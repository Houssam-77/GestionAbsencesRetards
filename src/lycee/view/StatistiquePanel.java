package lycee.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class StatistiquePanel extends JPanel {

    private final JLabel labelAbsences = creerValeur(Style.ROUGE);
    private final JLabel labelRetards = creerValeur(Style.ORANGE);
    private final JLabel labelJustifiees = creerValeur(Style.VERT);
    private final JLabel labelMoyenne = creerValeur(Style.BLEU);
    private final JButton boutonActualiser = new JButton("Actualiser");

    private final DefaultTableModel modeleClasses =
            creerModele(new String[] {"Classe", "Absences", "Retards"});
    private final DefaultTableModel modeleEleves =
            creerModele(new String[] {"Élève [classe]", "Absences"});
    private final JTable tableClasses = new JTable(modeleClasses);
    private final JTable tableEleves = new JTable(modeleEleves);
    private final JLabel compteurClasses = new JLabel(" ");
    private final JLabel compteurEleves = new JLabel(" ");

    public StatistiquePanel() {
        Style.page(this);

        Style.principal(boutonActualiser);
        Style.taille(boutonActualiser);

        // ----- Titre + bouton Actualiser -----
        JPanel boutonDroite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        boutonDroite.setOpaque(false);
        boutonDroite.add(boutonActualiser);

        JPanel barre = new JPanel(new BorderLayout());
        barre.setOpaque(false);
        barre.add(Style.entete("Statistiques", "Vue d'ensemble des absences et des retards"),
                BorderLayout.CENTER);
        barre.add(boutonDroite, BorderLayout.EAST);

        // ----- Quatre cartes de chiffres -----
        JPanel cartes = new JPanel(new GridLayout(1, 4, 16, 0));
        cartes.setOpaque(false);
        cartes.add(carteChiffre("Absences", labelAbsences));
        cartes.add(carteChiffre("Retards", labelRetards));
        cartes.add(carteChiffre("Absences justifiées", labelJustifiees));
        cartes.add(carteChiffre("Retard moyen", labelMoyenne));

        JPanel haut = new JPanel(new BorderLayout(0, 16));
        haut.setOpaque(false);
        haut.add(barre, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);

        // ----- Deux tableaux côte à côte -----
        JPanel centre = new JPanel(new GridLayout(1, 2, 16, 0));
        centre.setOpaque(false);
        centre.add(Style.carteListe("Absences et retards par classe", compteurClasses, tableClasses));
        centre.add(Style.carteListe("Top 5 des élèves les plus absents", compteurEleves, tableEleves));

        add(haut, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
    }

    // Une carte : petit titre gris + grand chiffre coloré
    private static JPanel carteChiffre(String titre, JLabel valeur) {
        JPanel carte = Style.carte(new BorderLayout(0, 6));
        carte.add(Style.etiquette(titre), BorderLayout.NORTH);
        carte.add(valeur, BorderLayout.CENTER);
        return carte;
    }

    private static JLabel creerValeur(Color couleur) {
        JLabel label = new JLabel("-");
        label.setFont(label.getFont().deriveFont(Font.BOLD, 30f));
        label.setForeground(couleur);
        return label;
    }

    private static DefaultTableModel creerModele(String[] colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    // ----- Affichage -----

    public void afficherResume(int totalAbsences, int totalRetards,
                               double pourcentageJustifiees, double dureeMoyenne) {
        labelAbsences.setText(String.valueOf(totalAbsences));
        labelRetards.setText(String.valueOf(totalRetards));
        labelJustifiees.setText(String.format("%.1f %%", pourcentageJustifiees));
        labelMoyenne.setText(String.format("%.1f min", dureeMoyenne));
    }

    public void afficherParClasse(Map<String, Integer> absences, Map<String, Integer> retards) {
        modeleClasses.setRowCount(0);
        for (String classe : absences.keySet()) {
            modeleClasses.addRow(new Object[] {
                    classe, absences.get(classe), retards.getOrDefault(classe, 0)});
        }
        Style.compter(compteurClasses, modeleClasses.getRowCount(), "classe", "classes");
    }

    public void afficherTopEleves(List<Map.Entry<String, Integer>> top) {
        modeleEleves.setRowCount(0);
        for (Map.Entry<String, Integer> entree : top) {
            modeleEleves.addRow(new Object[] {entree.getKey(), entree.getValue()});
        }
        Style.compter(compteurEleves, modeleEleves.getRowCount(), "élève", "élèves");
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