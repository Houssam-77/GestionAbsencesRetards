package lycee.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
    private final JLabel compteur = new JLabel("0 classe");

    // Tableau non modifiable directement : on passe par le formulaire
    private final DefaultTableModel modele = new DefaultTableModel(new String[] {"ID", "Nom", "Niveau"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    public ClassePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // ----- Formulaire dans une carte -----
        Style.champ(champNom, "Ex. : 2BAC SM A");
        Style.champ(champNiveau, "Ex. : 2BAC");
        Style.principal(boutonAjouter);
        Style.danger(boutonSupprimer);
        Style.secondaire(boutonModifier, boutonVider);
        Style.taille(boutonAjouter, boutonModifier, boutonSupprimer, boutonVider);

        JPanel champs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        champs.setOpaque(false);
        champs.add(Style.groupe("Nom de la classe", champNom));
        champs.add(Style.groupe("Niveau", champNiveau));

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutons.setOpaque(false);
        boutons.add(boutonAjouter);
        boutons.add(boutonModifier);
        boutons.add(boutonSupprimer);
        boutons.add(boutonVider);

        JPanel droite = new JPanel(new BorderLayout());
        droite.setOpaque(false);
        droite.add(boutons, BorderLayout.SOUTH);

        JPanel carteFormulaire = Style.carte(new BorderLayout(12, 0));
        carteFormulaire.add(champs, BorderLayout.WEST);
        carteFormulaire.add(droite, BorderLayout.CENTER);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(Style.entete("Classes", "Créez, modifiez et supprimez les classes du lycée"),
                BorderLayout.NORTH);
        haut.add(carteFormulaire, BorderLayout.CENTER);

        // ----- Tableau dans une carte -----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JLabel titreListe = new JLabel("Liste des classes");
        titreListe.setFont(titreListe.getFont().deriveFont(Font.BOLD, 15f));
        titreListe.setForeground(Style.TEXTE);
        compteur.setForeground(Style.GRIS_TEXTE);

        JPanel enteteListe = new JPanel(new BorderLayout());
        enteteListe.setOpaque(false);
        enteteListe.add(titreListe, BorderLayout.WEST);
        enteteListe.add(compteur, BorderLayout.EAST);

        JPanel carteTableau = Style.carte(new BorderLayout(0, 12));
        carteTableau.add(enteteListe, BorderLayout.NORTH);
        carteTableau.add(Style.defiler(table), BorderLayout.CENTER);

        add(haut, BorderLayout.NORTH);
        add(carteTableau, BorderLayout.CENTER);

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
        compteur.setText(classes.size() + (classes.size() > 1 ? " classes" : " classe"));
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