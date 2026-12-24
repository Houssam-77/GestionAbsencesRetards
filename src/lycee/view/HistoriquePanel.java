package lycee.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
    private final JLabel compteur = new JLabel("0 ligne");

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
        Style.page(this);

        Style.champ(champEleve, "Nom de l'élève", 220);
        Style.liste(comboType);
        Style.principal(boutonFiltrer);
        Style.secondaire(boutonReinitialiser);
        Style.taille(boutonFiltrer, boutonReinitialiser);

        // ----- Filtres dans une carte -----
        JPanel droite = new JPanel(new BorderLayout());
        droite.setOpaque(false);
        droite.add(Style.ligneBoutons(boutonFiltrer, boutonReinitialiser), BorderLayout.SOUTH);

        JPanel carteFiltres = Style.carte(new BorderLayout(12, 0));
        carteFiltres.add(Style.ligneChamps(
                Style.groupe("Type", comboType),
                Style.groupe("Élève (nom)", champEleve)), BorderLayout.WEST);
        carteFiltres.add(droite, BorderLayout.CENTER);

        // ----- Titre + portée (par exemple "Historique complet") -----
        labelPortee.setForeground(Style.BLEU);
        labelPortee.setFont(labelPortee.getFont().deriveFont(Font.BOLD, 12f));

        JPanel titre = new JPanel(new BorderLayout(0, 4));
        titre.setOpaque(false);
        titre.add(Style.entete("Historique", "Consultez les absences et les retards enregistrés"),
                BorderLayout.NORTH);
        titre.add(labelPortee, BorderLayout.SOUTH);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(titre, BorderLayout.NORTH);
        haut.add(carteFiltres, BorderLayout.CENTER);

        // ----- Tableau dans une carte -----
        table.setAutoCreateRowSorter(true);      // clic sur un en-tête = tri

        add(haut, BorderLayout.NORTH);
        add(Style.carteListe("Absences et retards", compteur, table), BorderLayout.CENTER);

        // Type en couleur
        Style.colorerColonne(table, 0, type -> {
            String t = type.toLowerCase();
            if (t.startsWith("absence")) {
                return Style.ROUGE;
            }
            if (t.startsWith("retard")) {
                return Style.ORANGE;
            }
            return null;
        });

        // Justifié ? en couleur
        Style.colorerColonne(table, 7, justifie -> {
            String t = justifie.toLowerCase();
            if (t.startsWith("non")) {
                return Style.ROUGE;
            }
            if (t.startsWith("oui") || t.startsWith("justifi")) {
                return Style.VERT;
            }
            return null;
        });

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
        Style.compter(compteur, lignes.size(), "ligne", "lignes");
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