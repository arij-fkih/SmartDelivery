package ui;

import dao.IColisDAO;
import dao.ILivraisonDAO;
import dao.ILivreurDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;

public class LivraisonPanel extends Ecran {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ILivraisonDAO dao;
    private final IColisDAO colisDAO;
    private final ILivreurDAO livreurDAO;
    private final JComboBox<String> cbColis = new JComboBox<>();
    private final JComboBox<Livreur> cbLivreur = new JComboBox<>();
    private final JTextField tfDate = new JTextField();
    private final JTextField tfRecherche = new JTextField(20);
    private final DefaultTableModel modele =
            modele("Colis", "Livreur", "Date prévue", "Livrée le", "Statut");
    private final JTable table = new JTable(modele);
    private List<Colis> colis = new ArrayList<>();
    private List<Livraison> liste = new ArrayList<>();

    public LivraisonPanel(ILivraisonDAO dao, IColisDAO colisDAO, ILivreurDAO livreurDAO) {
        super("Livraisons");
        this.dao = dao;
        this.colisDAO = colisDAO;
        this.livreurDAO = livreurDAO;
        Theme.champ(tfDate);
        Theme.champ(tfRecherche);
        cbColis.setBackground(Color.WHITE);
        cbLivreur.setBackground(Color.WHITE);

        JPanel formulaire = Theme.carte(new GridLayout(2, 3, 12, 8));
        formulaire.add(Theme.etiquette("Colis"));
        formulaire.add(Theme.etiquette("Livreur"));
        formulaire.add(Theme.etiquette("Date prévue (AAAA-MM-JJ)"));
        formulaire.add(cbColis);
        formulaire.add(cbLivreur);
        formulaire.add(tfDate);

        JButton creer = Theme.bouton("Créer la livraison", Theme.PRINCIPAL);
        JButton enCours = Theme.bouton("En cours", Theme.SOMBRE);
        JButton livree = Theme.bouton("Livrée", new Color(22, 163, 74));
        JButton echouee = Theme.bouton("Échouée", Theme.DANGER);
        JButton historique = Theme.bouton("Historique", Theme.NEUTRE);
        JButton chercher = Theme.bouton("Rechercher", Theme.PRINCIPAL);

        add(pile(titre("Suivi des livraisons"), formulaire,
                ligne(FlowLayout.LEFT, creer, enCours, livree, echouee, historique),
                ligne(FlowLayout.LEFT, Theme.etiquette("Référence ou livreur"), tfRecherche, chercher)),
                BorderLayout.NORTH);
        add(defilant(table), BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        creer.addActionListener(e -> creer());
        enCours.addActionListener(e -> changer(StatutLivraison.EN_COURS));
        livree.addActionListener(e -> changer(StatutLivraison.LIVREE));
        echouee.addActionListener(e -> changer(StatutLivraison.ECHOUEE));
        historique.addActionListener(e -> afficherHistorique());
        chercher.addActionListener(e -> charger());
        tfRecherche.addActionListener(e -> charger());
        actualiser();
    }

    @Override
    public void actualiser() {
        try {
            colis = colisDAO.rechercher("");
            cbColis.removeAllItems();
            for (Colis c : colis) cbColis.addItem(c.getReference() + " - " + c.getDestination());
            cbLivreur.removeAllItems();
            for (Livreur l : livreurDAO.rechercher("")) cbLivreur.addItem(l);
            tfDate.setText(LocalDate.now().toString());
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
        charger();
    }

    private void charger() {
        try {
            liste = dao.rechercher(tfRecherche.getText().trim());
            modele.setRowCount(0);
            for (Livraison l : liste) {
                String fin = l.getDateLivraison() == null ? "" : l.getDateLivraison().format(FORMAT);
                modele.addRow(new Object[]{l.getReference(), l.getLivreur(), l.getDatePrevue(),
                        fin, l.getStatut()});
            }
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void creer() {
        int i = cbColis.getSelectedIndex();
        Livreur livreur = (Livreur) cbLivreur.getSelectedItem();
        if (i < 0 || livreur == null) {
            erreur("Ajoutez d'abord un colis et un livreur.");
            return;
        }
        try {
            dao.creer(colis.get(i).getId(), livreur.getId(), LocalDate.parse(tfDate.getText().trim()));
            charger();
        } catch (DateTimeParseException ex) {
            erreur("Date invalide, format attendu : AAAA-MM-JJ.");
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private Livraison selection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            erreur("Sélectionnez une livraison.");
            return null;
        }
        return liste.get(ligne);
    }

    private void changer(StatutLivraison nouveau) {
        Livraison l = selection();
        if (l == null) return;
        try {
            dao.changerStatut(l.getId(), nouveau);
            charger();
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void afficherHistorique() {
        Livraison l = selection();
        if (l == null) return;
        try {
            StringBuilder texte = new StringBuilder();
            for (HistoriqueStatut h : dao.historique(l.getId())) {
                texte.append(h.getDate().format(FORMAT)).append("  :  ").append(h.getStatut()).append('\n');
            }
            JOptionPane.showMessageDialog(this, texte.toString(), "Historique - " + l.getReference(),
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }
}
