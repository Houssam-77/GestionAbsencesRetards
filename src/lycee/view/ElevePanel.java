package lycee.view;

import java.awt.BorderLayout;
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
    private final JLabel compteur = new JLabel("0 élève");

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] {"ID", "Nom", "Prénom", "Code Massar", "Date de naissance", "Classe"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    public ElevePanel() {
        Style.page(this);

        // ----- Formulaire dans une carte -----
        Style.champ(champNom, "Ex. : Alaoui");
        Style.champ(champPrenom, "Ex. : Karim");
        Style.champ(champMassar, "Ex. : R130012345");
        Style.champ(champDate, "AAAA-MM-JJ", 140);
        Style.liste(comboClasse);
        Style.principal(boutonAjouter);
        Style.danger(boutonSupprimer);
        Style.secondaire(boutonModifier, boutonVider);
        Style.taille(boutonAjouter, boutonModifier, boutonSupprimer, boutonVider);

        JPanel ligne1 = Style.ligneChamps(
                Style.groupe("Nom", champNom),
                Style.groupe("Prénom", champPrenom),
                Style.groupe("Code Massar", champMassar));

        JPanel droite = new JPanel(new BorderLayout());
        droite.setOpaque(false);
        droite.add(Style.ligneBoutons(boutonAjouter, boutonModifier, boutonSupprimer, boutonVider),
                BorderLayout.SOUTH);

        JPanel ligne2 = new JPanel(new BorderLayout(12, 0));
        ligne2.setOpaque(false);
        ligne2.add(Style.ligneChamps(
                Style.groupe("Date de naissance", champDate),
                Style.groupe("Classe", comboClasse)), BorderLayout.WEST);
        ligne2.add(droite, BorderLayout.CENTER);

        JPanel carteFormulaire = Style.carte(new BorderLayout());
        carteFormulaire.add(Style.lignes(ligne1, ligne2), BorderLayout.CENTER);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(Style.entete("Élèves", "Inscrivez les élèves et rattachez-les à une classe"),
                BorderLayout.NORTH);
        haut.add(carteFormulaire, BorderLayout.CENTER);

        // ----- Tableau dans une carte -----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(haut, BorderLayout.NORTH);
        add(Style.carteListe("Liste des élèves", compteur, table), BorderLayout.CENTER);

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
        Style.compter(compteur, eleves.size(), "élève", "élèves");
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