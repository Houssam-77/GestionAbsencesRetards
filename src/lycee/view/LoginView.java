package lycee.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginView extends JFrame {

    private final JTextField champLogin = new JTextField();
    private final JPasswordField champMotDePasse = new JPasswordField();
    private final JButton boutonConnexion = new JButton("Se connecter");
    private final JLabel labelErreur = new JLabel(" ");

    public LoginView() {
        super("Gestion des absences et des retards - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel racine = new JPanel(new GridLayout(1, 2));
        racine.add(construireBandeau());
        racine.add(construireFormulaire());
        setContentPane(racine);

        getRootPane().setDefaultButton(boutonConnexion);   // la touche Entrée valide
        setSize(820, 480);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // Volet gauche : dégradé bleu avec le nom de l'application
    private JPanel construireBandeau() {
        JPanel bandeau = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Style.BLEU_FONCE, 0, getHeight(), Style.BLEU_CLAIR));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bandeau.setLayout(new BoxLayout(bandeau, BoxLayout.Y_AXIS));
        bandeau.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titre = new JLabel("<html>Gestion des absences<br>et des retards</html>");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 30f));
        titre.setForeground(Color.WHITE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sousTitre = new JLabel("<html>Suivi des absences et des retards<br>des élèves du lycée</html>");
        sousTitre.setFont(sousTitre.getFont().deriveFont(15f));
        sousTitre.setForeground(Style.TEXTE_CLAIR);
        sousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        bandeau.add(Box.createVerticalGlue());
        bandeau.add(titre);
        bandeau.add(Box.createRigidArea(new Dimension(0, 16)));
        bandeau.add(sousTitre);
        bandeau.add(Box.createVerticalGlue());
        return bandeau;
    }

    // Volet droit : formulaire de connexion
    private JPanel construireFormulaire() {
        JPanel formulaire = new JPanel();
        formulaire.setLayout(new BoxLayout(formulaire, BoxLayout.Y_AXIS));
        formulaire.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        JLabel titre = new JLabel("Connexion");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 28f));

        JLabel sousTitre = new JLabel("Entrez vos identifiants pour continuer");
        sousTitre.setForeground(Style.GRIS_TEXTE);

        champLogin.putClientProperty("JTextField.placeholderText", "Votre login");
        champMotDePasse.putClientProperty("JTextField.placeholderText", "Votre mot de passe");
        champMotDePasse.putClientProperty("JPasswordField.showRevealButton", true);   // petit oeil

        labelErreur.setForeground(Style.ROUGE);

        Style.principal(boutonConnexion);
        boutonConnexion.setFont(boutonConnexion.getFont().deriveFont(Font.BOLD, 14f));

        formulaire.add(Box.createVerticalGlue());
        formulaire.add(aligner(titre));
        formulaire.add(Box.createRigidArea(new Dimension(0, 4)));
        formulaire.add(aligner(sousTitre));
        formulaire.add(Box.createRigidArea(new Dimension(0, 24)));
        formulaire.add(aligner(new JLabel("Login")));
        formulaire.add(Box.createRigidArea(new Dimension(0, 4)));
        formulaire.add(aligner(champLogin));
        formulaire.add(Box.createRigidArea(new Dimension(0, 14)));
        formulaire.add(aligner(new JLabel("Mot de passe")));
        formulaire.add(Box.createRigidArea(new Dimension(0, 4)));
        formulaire.add(aligner(champMotDePasse));
        formulaire.add(Box.createRigidArea(new Dimension(0, 10)));
        formulaire.add(aligner(labelErreur));
        formulaire.add(Box.createRigidArea(new Dimension(0, 10)));
        formulaire.add(aligner(boutonConnexion));
        formulaire.add(Box.createVerticalGlue());
        return formulaire;
    }

    // Aligne un composant à gauche et lui donne toute la largeur et une hauteur confortable
    private Component aligner(javax.swing.JComponent composant) {
        composant.setAlignmentX(Component.LEFT_ALIGNMENT);
        int hauteur = composant.getPreferredSize().height;
        boolean estChampOuBouton = (composant == champLogin || composant == champMotDePasse
                || composant == boutonConnexion);
        if (estChampOuBouton) {
            hauteur = 40;
        }
        composant.setMaximumSize(new Dimension(Integer.MAX_VALUE, hauteur));
        return composant;
    }

    // ----- Méthodes utilisées par le contrôleur (inchangées) -----

    public String getLogin() {
        return champLogin.getText();
    }

    public String getMotDePasse() {
        return new String(champMotDePasse.getPassword());
    }

    public void afficherErreur(String message) {
        labelErreur.setText("<html>" + message + "</html>");
    }

    public void viderMotDePasse() {
        champMotDePasse.setText("");
        champMotDePasse.requestFocusInWindow();
    }

    public void ajouterEcouteurConnexion(ActionListener ecouteur) {
        boutonConnexion.addActionListener(ecouteur);
    }
}