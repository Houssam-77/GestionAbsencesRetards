package lycee.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

// Toute l'apparence de l'application est définie ici, à un seul endroit
public final class Style {

    // ----- Couleurs -----
    public static final Color BLEU = new Color(0x25, 0x63, 0xEB);
    public static final Color BLEU_FONCE = new Color(0x1E, 0x40, 0xAF);
    public static final Color BLEU_CLAIR = new Color(0x3B, 0x82, 0xF6);
    public static final Color TEXTE_CLAIR = new Color(0xDB, 0xEA, 0xFE);
    public static final Color GRIS_TEXTE = new Color(0x64, 0x74, 0x8B);
    public static final Color ROUGE = new Color(0xDC, 0x26, 0x26);
    public static final Color FOND = new Color(0xF1, 0xF5, 0xF9);     // fond des pages
    public static final Color BORDURE = new Color(0xE2, 0xE8, 0xF0);  // traits fins
    public static final Color TEXTE = new Color(0x0F, 0x17, 0x2A);    // texte principal
    public static final Color VERT = new Color(0x16, 0xA3, 0x4A);
    public static final Color ORANGE = new Color(0xEA, 0x58, 0x0C);

    private Style() {
    }

    // À appeler une seule fois, au tout début de main()
    public static void installer() {
        // Couleur d'accent : sélection, focus, onglet actif...
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#2563eb"));
        FlatLightLaf.setup();

        // Coins arrondis
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.trackArc", 999);

        // Boutons plus confortables
        UIManager.put("Button.margin", new Insets(6, 16, 6, 16));

        // Onglets soulignés et plus hauts
        UIManager.put("TabbedPane.tabType", "underlined");
        UIManager.put("TabbedPane.tabHeight", 42);
        UIManager.put("TabbedPane.showTabSeparators", false);

        // Tableaux : lignes alternées, pas de lignes verticales
        UIManager.put("Table.alternateRowColor", new Color(0xF8, 0xFA, 0xFC));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("Table.gridColor", BORDURE);
        UIManager.put("TableHeader.background", new Color(0xF1, 0xF5, 0xF9));

        // Tableaux : texte moins collé au bord, sélection bleu clair
        UIManager.put("Table.cellMargins", new Insets(4, 12, 4, 12));
        UIManager.put("TableHeader.cellMargins", new Insets(4, 12, 4, 12));
        UIManager.put("Table.selectionBackground", new Color(0xDB, 0xEA, 0xFE));
        UIManager.put("Table.selectionForeground", new Color(0x1E, 0x3A, 0x8A));
        UIManager.put("Table.selectionInactiveBackground", new Color(0xE0, 0xE7, 0xFF));
        UIManager.put("Table.selectionInactiveForeground", new Color(0x1E, 0x3A, 0x8A));
    }

    // ----- Styles de boutons -----

    // Bouton d'action principale : bleu
    public static void principal(JButton... boutons) {
        for (JButton b : boutons) {
            b.putClientProperty("FlatLaf.style",
                    "background: #2563eb; foreground: #ffffff; hoverBackground: #1d4ed8; "
                    + "pressedBackground: #1e40af; borderWidth: 0; focusWidth: 0");
        }
    }

    // Bouton dangereux (supprimer, annuler) : rouge
    public static void danger(JButton... boutons) {
        for (JButton b : boutons) {
            b.putClientProperty("FlatLaf.style",
                    "background: #dc2626; foreground: #ffffff; hoverBackground: #b91c1c; "
                    + "pressedBackground: #991b1b; borderWidth: 0; focusWidth: 0");
        }
    }

    // Bouton d'avertissement (retard) : orange
    public static void avertissement(JButton... boutons) {
        for (JButton b : boutons) {
            b.putClientProperty("FlatLaf.style",
                    "background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; "
                    + "pressedBackground: #9a3412; borderWidth: 0; focusWidth: 0");
        }
    }

    // Bouton clair, pour un fond bleu (bandeau d'en-tête)
    public static void claire(JButton... boutons) {
        for (JButton b : boutons) {
            b.putClientProperty("FlatLaf.style",
                    "background: #ffffff; foreground: #1e40af; hoverBackground: #e0e7ff; "
                    + "pressedBackground: #c7d2fe; borderWidth: 0; focusWidth: 0");
        }
    }

    // Bouton secondaire : blanc avec un fin contour, pour un fond clair
    public static void secondaire(JButton... boutons) {
        for (JButton b : boutons) {
            b.putClientProperty("FlatLaf.style",
                    "background: #ffffff; foreground: #334155; borderColor: #cbd5e1; "
                    + "hoverBackground: #f1f5f9; pressedBackground: #e2e8f0; focusWidth: 0");
        }
    }

    // Donne la même hauteur (38 px) aux boutons d'un formulaire
    public static void taille(JButton... boutons) {
        for (JButton b : boutons) {
            b.setPreferredSize(new Dimension(b.getPreferredSize().width, 38));
        }
    }

    // ----- Éléments de page -----

    // Prépare un panneau d'écran : disposition, fond gris clair, marges
    public static void page(JPanel panneau) {
        panneau.setLayout(new BorderLayout(0, 16));
        panneau.setBackground(FOND);
        panneau.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    }

    // Titre de page + petite phrase d'explication en gris
    public static JPanel entete(String titre, String sousTitre) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);

        JLabel t = new JLabel(titre);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 24f));
        t.setForeground(TEXTE);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel s = new JLabel(sousTitre);
        s.setFont(s.getFont().deriveFont(Font.PLAIN, 13f));
        s.setForeground(GRIS_TEXTE);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(t);
        p.add(Box.createVerticalStrut(2));
        p.add(s);
        return p;
    }

    // Titre d'une section dans une carte
    public static JLabel titreSection(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        l.setForeground(TEXTE);
        return l;
    }

    // Carte : un panneau blanc à coins arrondis avec un fin contour
    public static JPanel carte(LayoutManager disposition) {
        return new Carte(disposition);
    }

    private static final class Carte extends JPanel {
        Carte(LayoutManager disposition) {
            super(disposition);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(BORDURE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ----- Formulaires -----

    // Petit titre gris au-dessus d'un champ
    public static JLabel etiquette(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
        l.setForeground(new Color(0x47, 0x55, 0x69));
        return l;
    }

    // Champ de saisie avec un texte d'aide grisé et une hauteur confortable
    public static void champ(JTextField champ, String aide) {
        champ(champ, aide, champ.getPreferredSize().width);
    }

    public static void champ(JTextField champ, String aide, int largeur) {
        champ.putClientProperty("JTextField.placeholderText", aide);
        champ.setPreferredSize(new Dimension(largeur, 38));
    }

    // Liste déroulante à la même hauteur que les champs
    public static void liste(JComboBox<?> liste) {
        liste.setPreferredSize(new Dimension(Math.max(liste.getPreferredSize().width, 200), 38));
    }

    // Étiquette + composant l'un sous l'autre
    public static JPanel groupe(String texte, JComponent composant) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));

        JLabel l = etiquette(texte);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        composant.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(composant);
        return p;
    }

    // Plusieurs groupes côte à côte, alignés à gauche
    public static JPanel ligneChamps(JComponent... groupes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        for (JComponent g : groupes) {
            p.add(g);
        }
        return p;
    }

    // Boutons alignés à droite
    public static JPanel ligneBoutons(JButton... boutons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);
        for (JButton b : boutons) {
            p.add(b);
        }
        return p;
    }

    // Boutons alignés à gauche
    public static JPanel ligneBoutonsGauche(JButton... boutons) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);
        for (int i = 0; i < boutons.length; i++) {
            p.add(boutons[i]);
            if (i < boutons.length - 1) {
                p.add(Box.createHorizontalStrut(8));
            }
        }
        return p;
    }

    // Plusieurs lignes l'une sous l'autre
    public static JPanel lignes(JComponent... lignes) {
        JPanel p = new JPanel(new GridLayout(lignes.length, 1, 0, 12));
        p.setOpaque(false);
        for (JComponent l : lignes) {
            p.add(l);
        }
        return p;
    }

    // ----- Tableaux -----

    // Applique le style commun à un tableau
    public static void tableau(JTable table) {
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDURE);
        table.setFillsViewportHeight(true);

        JTableHeader entete = table.getTableHeader();
        entete.setReorderingAllowed(false);
        entete.setFont(entete.getFont().deriveFont(Font.BOLD));
        entete.setForeground(new Color(0x47, 0x55, 0x69));
        entete.setPreferredSize(new Dimension(entete.getPreferredSize().width, 40));
    }

    // Tableau + barre de défilement sans bordure (pour le mettre dans une carte)
    public static JScrollPane defiler(JTable table) {
        tableau(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    // Carte "liste" : titre + compteur en haut, tableau dessous
    public static JPanel carteListe(String titre, JLabel compteur, JTable table) {
        compteur.setForeground(GRIS_TEXTE);

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(titreSection(titre), BorderLayout.WEST);
        entete.add(compteur, BorderLayout.EAST);

        JPanel carte = carte(new BorderLayout(0, 12));
        carte.add(entete, BorderLayout.NORTH);
        carte.add(defiler(table), BorderLayout.CENTER);
        return carte;
    }

    // Écrit "3 classes" ou "1 classe" dans le compteur
    public static void compter(JLabel compteur, int nombre, String singulier, String pluriel) {
        compteur.setText(nombre + " " + (nombre > 1 ? pluriel : singulier));
    }

    // Colore le texte d'une colonne selon sa valeur (la fonction renvoie null = couleur normale)
    public static void colorerColonne(JTable table, int colonne, Function<String, Color> couleurs) {
        table.getColumnModel().getColumn(colonne).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valeur,
                    boolean selectionne, boolean focus, int ligne, int col) {
                Component c = super.getTableCellRendererComponent(t, valeur, selectionne, focus, ligne, col);
                Color couleur = couleurs.apply(String.valueOf(valeur));
                if (couleur != null && !selectionne) {
                    c.setForeground(couleur);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });
    }
}