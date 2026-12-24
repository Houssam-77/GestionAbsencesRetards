package lycee.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;

import lycee.model.Utilisateur;

public class MainView extends JFrame {

    private final JButton boutonDeconnexion = new JButton("Se déconnecter");
    private final JTabbedPane onglets = new JTabbedPane();

    public MainView(Utilisateur utilisateur) {
        super("Gestion des absences et des retards");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(960, 620));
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
        Style.taille(boutonDeconnexion);
        JPanel droite = new JPanel(new GridBagLayout());     // centre le bouton verticalement
        droite.setOpaque(false);
        droite.add(boutonDeconnexion);

        entete.add(gauche, BorderLayout.WEST);
        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    // Page d'accueil : une carte centrée sur fond gris clair
    private JPanel construireAccueil(Utilisateur utilisateur) {
        JLabel bonjour = new JLabel("Bonjour, " + utilisateur.getNomComplet());
        bonjour.setFont(bonjour.getFont().deriveFont(Font.BOLD, 26f));
        bonjour.setForeground(Style.TEXTE);

        JLabel role = new JLabel(utilisateur.getRole());
        role.setFont(role.getFont().deriveFont(Font.BOLD, 13f));
        role.setForeground(Style.BLEU);

        JLabel aide = new JLabel("Utilisez les onglets ci-dessus pour naviguer dans l'application.");
        aide.setForeground(Style.GRIS_TEXTE);

        JLabel titreDroits = Style.etiquette("VOS DROITS");

        // Les droits viennent des méthodes polymorphes du modèle (pas de instanceof)
        JPanel contenu = new JPanel();
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.setOpaque(false);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 56, 24, 56));

        contenu.add(centrer(new Avatar(initiales(utilisateur.getNomComplet()))));
        contenu.add(Box.createRigidArea(new Dimension(0, 16)));
        contenu.add(centrer(bonjour));
        contenu.add(Box.createRigidArea(new Dimension(0, 6)));
        contenu.add(centrer(role));
        contenu.add(Box.createRigidArea(new Dimension(0, 20)));
        contenu.add(centrer(new JSeparator()));
        contenu.add(Box.createRigidArea(new Dimension(0, 16)));
        contenu.add(centrer(titreDroits));
        contenu.add(Box.createRigidArea(new Dimension(0, 8)));
        contenu.add(centrer(ligneDroit("Gérer les utilisateurs", utilisateur.peutGererUtilisateurs())));
        contenu.add(centrer(ligneDroit("Enregistrer les absences et retards",
                utilisateur.peutEnregistrerAbsences())));
        contenu.add(centrer(ligneDroit("Consulter tout l'historique",
                utilisateur.peutConsulterToutHistorique())));
        contenu.add(Box.createRigidArea(new Dimension(0, 20)));
        contenu.add(centrer(aide));

        JPanel carte = Style.carte(new BorderLayout());
        carte.add(contenu, BorderLayout.CENTER);

        JPanel accueil = new JPanel(new GridBagLayout());
        accueil.setBackground(Style.FOND);
        accueil.add(carte);
        return accueil;
    }

    // Une ligne "droit : Oui / Non" en vert ou en rouge
    private JPanel ligneDroit(String texte, boolean autorise) {
        JLabel gauche = new JLabel(texte);
        gauche.setForeground(Style.TEXTE);

        JLabel droite = new JLabel(autorise ? "Oui" : "Non");
        droite.setFont(droite.getFont().deriveFont(Font.BOLD));
        droite.setForeground(autorise ? Style.VERT : Style.ROUGE);

        JPanel ligne = new JPanel(new BorderLayout());
        ligne.setOpaque(false);
        ligne.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        ligne.add(gauche, BorderLayout.WEST);
        ligne.add(droite, BorderLayout.EAST);
        ligne.setPreferredSize(new Dimension(360, 28));
        ligne.setMaximumSize(new Dimension(360, 28));
        return ligne;
    }

    // "Houssam Bensabeh" -> "HB"
    private static String initiales(String nomComplet) {
        String[] mots = nomComplet.trim().split("\\s+");
        String premier = mots[0].isEmpty() ? "?" : mots[0].substring(0, 1);
        String dernier = (mots.length > 1) ? mots[mots.length - 1].substring(0, 1) : "";
        return (premier + dernier).toUpperCase();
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

    // Pastille ronde bleue avec les initiales de l'utilisateur
    private static final class Avatar extends JComponent {
        private final String texte;

        Avatar(String texte) {
            this.texte = texte;
            Dimension taille = new Dimension(76, 76);
            setPreferredSize(taille);
            setMinimumSize(taille);
            setMaximumSize(taille);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Style.BLEU);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(getFont().deriveFont(Font.BOLD, 26f));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(texte)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(texte, x, y);
            g2.dispose();
        }
    }
}