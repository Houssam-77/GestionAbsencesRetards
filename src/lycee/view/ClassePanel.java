package lycee.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import lycee.model.Classe;

public class ClassePanel extends JPanel {

    private final JTextField champNom = new JTextField(14);
    private final JTextField champNiveau = new JTextField(14);
    private final JButton boutonAjouter = new JButton("Ajouter");
    private final JButton boutonModifier = new JButton("Modifier");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonVider = new JButton("Vider");

    // Tableau non modifiable directement : on passe par le formulaire
    private final DefaultTableModel modele = new DefaultTableModel(new String[] {"ID", "Nom", "Niveau"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    public ClassePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formulaire = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        formulaire.add(new JLabel("Nom :"));
        formulaire.add(champNom);
        formulaire.add(new JLabel("Niveau :"));
        formulaire.add(champNiveau);
        formulaire.add(boutonAjouter);
        formulaire.add(boutonModifier);
        formulaire.add(boutonSupprimer);
        formulaire.add(boutonVider);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        add(formulaire, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Quand on clique sur une ligne, le formulaire se remplit (comportement purement visuel)
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                champNom.setText(getNomSelectionne());
                champNiveau.setText(String.valueOf(modele.getValueAt(table.getSelectedRow(), 2)));
            }
        });

        boutonVider.addActionListener(e -> viderFormulaire());
    }

    // ----- Méthodes utilisées par le contrôleur -----

    public void afficherClasses(List<Classe> classes) {
        modele.setRowCount(0);
        for (Classe c : classes) {
            modele.addRow(new Object[] {c.getId(), c.getNom(), c.getNiveau()});
        }
    }

    public String getNom() {
        return champNom.getText();
    }

    public String getNiveau() {
        return champNiveau.getText();
    }

    // -1 si aucune ligne n'est sélectionnée
    public int getIdSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            return -1;
        }
        return (Integer) modele.getValueAt(ligne, 0);
    }

    public String getNomSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            return "";
        }
        return String.valueOf(modele.getValueAt(ligne, 1));
    }

    public void viderFormulaire() {
        champNom.setText("");
        champNiveau.setText("");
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

    public void ajouterEcouteurAjouter(ActionListener l) {
        boutonAjouter.addActionListener(l);
    }

    public void ajouterEcouteurModifier(ActionListener l) {
        boutonModifier.addActionListener(l);
    }

    public void ajouterEcouteurSupprimer(ActionListener l) {
        boutonSupprimer.addActionListener(l);
    }
}