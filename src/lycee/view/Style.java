package lycee.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.Collections;

import javax.swing.JButton;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

// Toute l'apparence de l'application est définie ici, à un seul endroit
public final class Style {

    public static final Color BLEU = new Color(0x25, 0x63, 0xEB);
    public static final Color BLEU_FONCE = new Color(0x1E, 0x40, 0xAF);
    public static final Color BLEU_CLAIR = new Color(0x3B, 0x82, 0xF6);
    public static final Color TEXTE_CLAIR = new Color(0xDB, 0xEA, 0xFE);
    public static final Color GRIS_TEXTE = new Color(0x64, 0x74, 0x8B);
    public static final Color ROUGE = new Color(0xDC, 0x26, 0x26);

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
        UIManager.put("Table.gridColor", new Color(0xE2, 0xE8, 0xF0));
        UIManager.put("TableHeader.background", new Color(0xF1, 0xF5, 0xF9));
    }

    // ----- Styles de boutons (utilisables partout) -----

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

    // Bouton clair, pour un fond bleu (bandeau d'en-tête)
    public static void claire(JButton... boutons) {
        for (JButton b : boutons) {
            b.putClientProperty("FlatLaf.style",
                    "background: #ffffff; foreground: #1e40af; hoverBackground: #e0e7ff; "
                    + "pressedBackground: #c7d2fe; borderWidth: 0; focusWidth: 0");
        }
    }
}