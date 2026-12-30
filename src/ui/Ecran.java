package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Base commune aux écrans : titre, mise en page et messages
public abstract class Ecran extends JPanel {
    protected Ecran(String titre) {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    // Rechargement des données à l'ouverture de l'écran
    public abstract void actualiser();

    protected JLabel titre(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(Theme.TITRE);
        l.setForeground(Theme.SOMBRE);
        return l;
    }

    protected static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int l, int c) { return false; }
        };
    }

    protected static JScrollPane defilant(JTable table) {
        Theme.tableau(table);
        JScrollPane p = new JScrollPane(table);
        p.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
        return p;
    }

    protected static JPanel ligne(int alignement, JComponent... composants) {
        JPanel p = new JPanel(new FlowLayout(alignement, 8, 0));
        p.setOpaque(false);
        for (JComponent c : composants) p.add(c);
        return p;
    }

    protected static JPanel pile(JComponent... composants) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        for (JComponent c : composants) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            p.add(c);
            p.add(Box.createVerticalStrut(12));
        }
        return p;
    }

    protected void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
