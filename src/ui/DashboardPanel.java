package ui;

import dao.ILivraisonDAO;
import dao.IStatistiqueDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Livraison;

public class DashboardPanel extends Ecran {
    private final IStatistiqueDAO stats;
    private final ILivraisonDAO livraisons;
    private final JLabel[] valeurs = new JLabel[5];
    private final DefaultTableModel modele = modele("Colis", "Livreur", "Statut");

    public DashboardPanel(IStatistiqueDAO stats, ILivraisonDAO livraisons) {
        super("Tableau de bord");
        this.stats = stats;
        this.livraisons = livraisons;

        String[] noms = {"Colis", "En attente", "En cours", "Livrées", "Aujourd'hui"};
        JPanel cartes = new JPanel(new GridLayout(1, 5, 12, 0));
        cartes.setOpaque(false);
        for (int i = 0; i < noms.length; i++) {
            valeurs[i] = new JLabel("0");
            valeurs[i].setFont(new Font("Segoe UI", Font.BOLD, 34));
            valeurs[i].setForeground(Theme.PRINCIPAL);
            JPanel carte = Theme.carte(new BorderLayout());
            carte.add(valeurs[i], BorderLayout.CENTER);
            carte.add(Theme.etiquette(noms[i]), BorderLayout.SOUTH);
            cartes.add(carte);
        }
        JButton rafraichir = Theme.bouton("Actualiser", Theme.PRINCIPAL);
        rafraichir.addActionListener(e -> actualiser());

        add(pile(titre("Tableau de bord"), cartes, ligne(FlowLayout.LEFT, rafraichir),
                Theme.etiquette("Livraisons prévues aujourd'hui")), BorderLayout.NORTH);
        add(defilant(new JTable(modele)), BorderLayout.CENTER);
        actualiser();
    }

    @Override
    public void actualiser() {
        try {
            int[] v = stats.indicateurs();
            for (int i = 0; i < v.length; i++) valeurs[i].setText(String.valueOf(v[i]));
            modele.setRowCount(0);
            for (Livraison l : livraisons.rechercher("")) {
                if (l.getDatePrevue().equals(LocalDate.now())) {
                    modele.addRow(new Object[]{l.getReference(), l.getLivreur(), l.getStatut()});
                }
            }
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }
}
