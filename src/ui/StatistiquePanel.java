package ui;

import dao.IStatistiqueDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class StatistiquePanel extends Ecran {
    private final IStatistiqueDAO dao;
    private final JTextField tfDebut = new JTextField(LocalDate.now().minusMonths(1).toString(), 10);
    private final JTextField tfFin = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel resume = new JLabel();
    private final DefaultTableModel parStatut = modele("Statut", "Nombre");
    private final DefaultTableModel parLivreur = modele("Livreur", "Total", "Livrées", "Échouées");

    public StatistiquePanel(IStatistiqueDAO dao) {
        super("Statistiques");
        this.dao = dao;
        Theme.champ(tfDebut);
        Theme.champ(tfFin);
        resume.setFont(Theme.GRAS);
        JButton calculer = Theme.bouton("Calculer", Theme.PRINCIPAL);
        calculer.addActionListener(e -> actualiser());

        JPanel carte = Theme.carte(new BorderLayout());
        carte.add(resume);
        add(pile(titre("Statistiques"),
                ligne(FlowLayout.LEFT, Theme.etiquette("Du"), tfDebut, Theme.etiquette("au"), tfFin, calculer),
                carte), BorderLayout.NORTH);

        JPanel tableaux = new JPanel(new GridLayout(1, 2, 14, 0));
        tableaux.setOpaque(false);
        tableaux.add(defilant(new JTable(parStatut)));
        tableaux.add(defilant(new JTable(parLivreur)));
        add(tableaux, BorderLayout.CENTER);
        actualiser();
    }

    @Override
    public void actualiser() {
        try {
            LocalDate debut = LocalDate.parse(tfDebut.getText().trim());
            LocalDate fin = LocalDate.parse(tfFin.getText().trim());
            if (fin.isBefore(debut)) {
                erreur("La date de fin précède la date de début.");
                return;
            }
            parStatut.setRowCount(0);
            for (Object[] l : dao.parStatut(debut, fin)) parStatut.addRow(l);
            parLivreur.setRowCount(0);
            for (Object[] l : dao.parLivreur(debut, fin)) parLivreur.addRow(l);
            Double[] p = dao.performances(debut, fin);
            resume.setText("Taux de réussite : "
                    + (p[0] == null ? "-" : String.format("%.1f %%", p[0]))
                    + "      Délai moyen : "
                    + (p[1] == null ? "-" : String.format("%.1f jours", p[1])));
        } catch (DateTimeParseException ex) {
            erreur("Date invalide, format attendu : AAAA-MM-JJ.");
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }
}
