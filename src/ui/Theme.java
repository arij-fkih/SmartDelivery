package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Couleurs, polices et styles communs à tous les écrans
public class Theme {
    public static final Color SOMBRE = new Color(30, 41, 59);
    public static final Color PRINCIPAL = new Color(37, 99, 235);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color NEUTRE = new Color(100, 116, 139);
    public static final Color FOND = new Color(241, 245, 249);
    public static final Color BORDURE = new Color(203, 213, 225);

    public static final Font TITRE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font TEXTE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font GRAS = new Font("Segoe UI", Font.BOLD, 14);

    private Theme() { }

    public static JButton bouton(String texte, Color couleur) {
        JButton b = new JButton(texte);
        b.setUI(new BasicButtonUI());
        b.setFont(GRAS);
        b.setBackground(couleur);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void champ(JTextField tf) {
        tf.setFont(TEXTE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    public static JLabel etiquette(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(GRAS);
        l.setForeground(SOMBRE);
        return l;
    }

    public static JPanel carte(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        return p;
    }

    public static void tableau(JTable t) {
        t.setFont(TEXTE);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setGridColor(FOND);
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(SOMBRE);
        t.setFillsViewportHeight(true);

        JTableHeader entete = t.getTableHeader();
        DefaultTableCellRenderer rendu = new DefaultTableCellRenderer();
        rendu.setBackground(SOMBRE);
        rendu.setForeground(Color.WHITE);
        rendu.setFont(GRAS);
        rendu.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        entete.setDefaultRenderer((table, v, sel, foc, l, c) -> {
            rendu.getTableCellRendererComponent(table, v, false, false, l, c);
            rendu.setFont(GRAS);
            rendu.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
            return rendu;
        });
    }
}
