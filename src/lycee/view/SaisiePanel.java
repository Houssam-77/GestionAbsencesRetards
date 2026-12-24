package lycee.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    private final JLabel compteur = new JLabel("0 élève");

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
        Style.page(this);

        Style.liste(comboClasse);
        Style.liste(comboSeance);
        comboSeance.setPreferredSize(new Dimension(380, 38));      // le texte d'une séance est long
        Style.champ(champDuree, "Ex. : 10", 110);
        Style.champ(champMotif, "Ex. : certificat médical", 320);
        Style.danger(boutonAbsent);
        Style.avertissement(boutonRetard);
        Style.principal(boutonJustifier);
        Style.secondaire(boutonAnnuler);
        Style.taille(boutonAbsent, boutonRetard, boutonJustifier, boutonAnnuler);

        // ----- Haut : titre + choix de la classe et de la séance -----
        JPanel carteChoix = Style.carte(new BorderLayout());
        carteChoix.add(Style.ligneChamps(
                Style.groupe("Classe", comboClasse),
                Style.groupe("Séance", comboSeance)), BorderLayout.CENTER);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(Style.entete("Saisie des absences et des retards",
                "Choisissez une classe et une séance, sélectionnez un élève, puis enregistrez son statut"),
                BorderLayout.NORTH);
        haut.add(carteChoix, BorderLayout.CENTER);

        // ----- Bas : durée, motif et boutons d'action -----
        JPanel carteActions = Style.carte(new BorderLayout());
        carteActions.add(Style.lignes(
                Style.ligneChamps(
                        Style.groupe("Durée du retard (minutes)", champDuree),
                        Style.groupe("Motif de justification", champMotif)),
                Style.ligneBoutonsGauche(boutonAbsent, boutonRetard, boutonJustifier, boutonAnnuler)),
                BorderLayout.CENTER);

        // ----- Centre : élèves de la classe -----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(haut, BorderLayout.NORTH);
        add(Style.carteListe("Élèves de la classe", compteur, table), BorderLayout.CENTER);
        add(carteActions, BorderLayout.SOUTH);

        // Le statut est affiché en couleur
        Style.colorerColonne(table, 3, statut -> {
            String t = statut.toLowerCase();
            if (t.contains("retard")) {
                return Style.ORANGE;
            }
            if (t.contains("absent")) {
                return Style.ROUGE;
            }
            if (t.startsWith("pr")) {
                return Style.VERT;
            }
            return null;
        });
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
        Style.compter(compteur, affiches.size(), "élève", "élèves");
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