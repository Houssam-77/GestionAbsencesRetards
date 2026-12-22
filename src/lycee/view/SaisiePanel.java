package lycee.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
import lycee.model.Seance;

public class SaisiePanel extends JPanel {

    private final JComboBox<Classe> comboClasse = new JComboBox<>();
    private final JComboBox<Seance> comboSeance = new JComboBox<>();
    private final JTextField champDuree = new JTextField(4);
    private final JTextField champMotif = new JTextField(20);

    private final JButton boutonAbsent = new JButton("Marquer absent");
    private final JButton boutonRetard = new JButton("Marquer en retard");
    private final JButton boutonJustifier = new JButton("Justifier");
    private final JButton boutonAnnuler = new JButton("Annuler la saisie");

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"ID", "Élève", "Code Massar", "Statut pour cette séance"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    // Élèves affichés, dans le même ordre que les lignes du tableau
    private List<Eleve> affiches = new ArrayList<>();

    // Vrai pendant qu'on remplit les listes par programme : on ignore alors les événements
    private boolean miseAJour = false;

    public SaisiePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        haut.add(new JLabel("Classe :"));
        haut.add(comboClasse);
        haut.add(new JLabel("Séance :"));
        haut.add(comboSeance);

        JPanel ligneRetard = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligneRetard.add(new JLabel("Durée du retard (minutes) :"));
        ligneRetard.add(champDuree);
        ligneRetard.add(new JLabel("Motif de justification :"));
        ligneRetard.add(champMotif);

        JPanel ligneBoutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ligneBoutons.add(boutonAbsent);
        ligneBoutons.add(boutonRetard);
        ligneBoutons.add(boutonJustifier);
        ligneBoutons.add(boutonAnnuler);

        JPanel bas = new JPanel(new GridLayout(2, 1));
        bas.add(ligneRetard);
        bas.add(ligneBoutons);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
    }

    // ----- Affichage -----

    public void afficherClasses(List<Classe> classes) {
        miseAJour = true;
        try {
            comboClasse.removeAllItems();
            for (Classe c : classes) {
                comboClasse.addItem(c);
            }
        } finally {
            miseAJour = false;
        }
    }

    public void afficherSeances(List<Seance> seances) {
        miseAJour = true;
        try {
            comboSeance.removeAllItems();
            for (Seance s : seances) {
                comboSeance.addItem(s);
            }
        } finally {
            miseAJour = false;
        }
    }

    // statuts : id de l'élève -> texte du statut (les élèves absents de la Map sont "Présent")
    public void afficherEleves(List<Eleve> eleves, Map<Integer, String> statuts) {
        int idAvant = getIdEleveSelectionne();          // pour garder la sélection

        affiches = new ArrayList<>(eleves);
        modele.setRowCount(0);
        for (Eleve e : affiches) {
            modele.addRow(new Object[] {
                    e.getId(), e.getNomComplet(), e.getCodeMassar(),
                    statuts.getOrDefault(e.getId(), "Présent")});
        }
        for (int i = 0; i < affiches.size(); i++) {
            if (affiches.get(i).getId() == idAvant) {
                table.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    public void viderChampsSaisie() {
        champDuree.setText("");
        champMotif.setText("");
    }

    // ----- Lecture -----

    public int getIdClasseChoisie() {
        Classe c = (Classe) comboClasse.getSelectedItem();
        return (c == null) ? -1 : c.getId();
    }

    public int getIdSeanceChoisie() {
        Seance s = (Seance) comboSeance.getSelectedItem();
        return (s == null) ? -1 : s.getId();
    }

    public int getIdEleveSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0 || ligne >= affiches.size()) {
            return -1;
        }
        return affiches.get(ligne).getId();
    }

    public String getNomEleveSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0 || ligne >= affiches.size()) {
            return "";
        }
        return affiches.get(ligne).getNomComplet();
    }

    public String getDuree() {
        return champDuree.getText();
    }

    public String getMotif() {
        return champMotif.getText();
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

    public void ajouterEcouteurClasse(ActionListener l) {
        comboClasse.addActionListener(e -> {
            if (!miseAJour) {
                l.actionPerformed(e);
            }
        });
    }

    public void ajouterEcouteurSeance(ActionListener l) {
        comboSeance.addActionListener(e -> {
            if (!miseAJour) {
                l.actionPerformed(e);
            }
        });
    }

    public void ajouterEcouteurAbsent(ActionListener l) {
        boutonAbsent.addActionListener(l);
    }

    public void ajouterEcouteurRetard(ActionListener l) {
        boutonRetard.addActionListener(l);
    }

    public void ajouterEcouteurJustifier(ActionListener l) {
        boutonJustifier.addActionListener(l);
    }

    public void ajouterEcouteurAnnuler(ActionListener l) {
        boutonAnnuler.addActionListener(l);
    }

    public void ajouterEcouteurAffichage(Runnable action) {
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                action.run();
            }
        });
    }
}