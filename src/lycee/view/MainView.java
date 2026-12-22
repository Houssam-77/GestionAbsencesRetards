package lycee.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import lycee.model.Utilisateur;

public class MainView extends JFrame {

    private final JButton boutonDeconnexion = new JButton("Se déconnecter");
    private final JTabbedPane onglets = new JTabbedPane();

    public MainView(Utilisateur utilisateur) {
        super("Gestion des absences et des retards");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        onglets.addTab("Accueil", construireAccueil(utilisateur));

        setLayout(new BorderLayout());
        add(construireEntete(utilisateur), BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
    }

    // Bandeau bleu en haut : titre, utilisateur connecté, bouton de déconnexion
    private JPanel construireEntete(Utilisateur utilisateur) {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(Style.BLEU);
        entete.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel titre = new JLabel("Gestion des absences et des retards");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        titre.setForeground(Color.WHITE);

        JLabel connecte = new JLabel(utilisateur.getNomComplet() + "   |   " + utilisateur.getRole());
        connecte.setForeground(Style.TEXTE_CLAIR);

        JPanel gauche = new JPanel();
        gauche.setOpaque(false);
        gauche.setLayout(new BoxLayout(gauche, BoxLayout.Y_AXIS));
        gauche.add(titre);
        gauche.add(Box.createRigidArea(new Dimension(0, 3)));
        gauche.add(connecte);

        Style.claire(boutonDeconnexion);
        JPanel droite = new JPanel(new GridBagLayout());     // centre le bouton verticalement
        droite.setOpaque(false);
        droite.add(boutonDeconnexion);

        entete.add(gauche, BorderLayout.WEST);
        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    // Page d'accueil : une carte centrée
    private JPanel construireAccueil(Utilisateur utilisateur) {
        JLabel bonjour = new JLabel("Bonjour, " + utilisateur.getNomComplet());
        bonjour.setFont(bonjour.getFont().deriveFont(Font.BOLD, 28f));

        JLabel role = new JLabel("Rôle : " + utilisateur.getRole());
        role.setFont(role.getFont().deriveFont(Font.BOLD, 16f));
        role.setForeground(Style.BLEU);

        JLabel aide = new JLabel("Utilisez les onglets ci-dessus pour naviguer dans l'application.");
        aide.setForeground(Style.GRIS_TEXTE);

        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2, 0xE8, 0xF0)),
                BorderFactory.createEmptyBorder(36, 56, 36, 56)));
        carte.add(centrer(bonjour));
        carte.add(Box.createRigidArea(new Dimension(0, 10)));
        carte.add(centrer(role));
        carte.add(Box.createRigidArea(new Dimension(0, 20)));
        carte.add(centrer(aide));

        JPanel accueil = new JPanel(new GridBagLayout());
        accueil.add(carte);
        return accueil;
    }

    private JComponent centrer(JComponent composant) {
        composant.setAlignmentX(Component.CENTER_ALIGNMENT);
        return composant;
    }

    // Le contrôleur ajoute les onglets autorisés pour le rôle connecté
    public void ajouterOnglet(String titre, JComponent contenu) {
        onglets.addTab(titre, contenu);
    }

    public void ajouterEcouteurDeconnexion(ActionListener ecouteur) {
        boutonDeconnexion.addActionListener(ecouteur);
    }
}