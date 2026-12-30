package ui;

import dao.IClientDAO;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Client;
import util.Validator;

public class ClientPanel extends Ecran {
    private final IClientDAO dao;
    private final JTextField tfNom = new JTextField();
    private final JTextField tfPrenom = new JTextField();
    private final JTextField tfTelephone = new JTextField();
    private final JTextField tfAdresse = new JTextField();
    private final JTextField tfRecherche = new JTextField(20);

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"ID", "Nom", "Prénom", "Téléphone", "Adresse"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) { return false; }
    };
    private final JTable table = new JTable(modele);

    public ClientPanel(IClientDAO dao) {
        super("Clients");
        this.dao = dao;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Gestion des clients");
        titre.setFont(Theme.TITRE);
        titre.setForeground(Theme.SOMBRE);

        for (JTextField tf : new JTextField[]{tfNom, tfPrenom, tfTelephone, tfAdresse, tfRecherche}) {
            Theme.champ(tf);
        }

        // Deux lignes : libellé, champ, libellé, champ
        JPanel formulaire = Theme.carte(new GridLayout(2, 4, 12, 10));
        formulaire.add(Theme.etiquette("Nom"));
        formulaire.add(tfNom);
        formulaire.add(Theme.etiquette("Prénom"));
        formulaire.add(tfPrenom);
        formulaire.add(Theme.etiquette("Téléphone"));
        formulaire.add(tfTelephone);
        formulaire.add(Theme.etiquette("Adresse"));
        formulaire.add(tfAdresse);

        JButton btnAjouter = Theme.bouton("Ajouter", Theme.PRINCIPAL);
        JButton btnModifier = Theme.bouton("Modifier", Theme.SOMBRE);
        JButton btnSupprimer = Theme.bouton("Supprimer", Theme.DANGER);
        JButton btnVider = Theme.bouton("Vider", Theme.NEUTRE);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        boutons.setOpaque(false);
        boutons.add(btnAjouter);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);
        boutons.add(btnVider);

        JButton btnRechercher = Theme.bouton("Rechercher", Theme.PRINCIPAL);
        JPanel recherche = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        recherche.setOpaque(false);
        recherche.add(Theme.etiquette("Nom ou téléphone"));
        recherche.add(tfRecherche);
        recherche.add(btnRechercher);

        JPanel actions = new JPanel(new BorderLayout(0, 10));
        actions.setOpaque(false);
        actions.add(boutons, BorderLayout.NORTH);
        actions.add(recherche, BorderLayout.SOUTH);

        JPanel haut = new JPanel(new BorderLayout(0, 14));
        haut.setOpaque(false);
        haut.add(titre, BorderLayout.NORTH);
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(actions, BorderLayout.SOUTH);

        Theme.tableau(table);
        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(BorderFactory.createLineBorder(Theme.BORDURE));

        add(haut, BorderLayout.NORTH);
        add(defilement, BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> afficherSelection());
        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnVider.addActionListener(e -> vider());
        btnRechercher.addActionListener(e -> charger());
        tfRecherche.addActionListener(e -> charger());

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        charger();
    }

    private void charger() {
        try {
            var clients = dao.rechercher(tfRecherche.getText().trim());
            modele.setRowCount(0);
            for (Client c : clients) {
                modele.addRow(new Object[]{c.getId(), c.getNom(), c.getPrenom(),
                        c.getTelephone(), c.getAdresse()});
            }
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void ajouter() {
        Client c = lireFormulaire(0);
        if (c == null) return;
        try {
            dao.ajouter(c);
            vider();
            charger();
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void modifier() {
        int id = idSelectionne();
        if (id < 0) return;
        Client c = lireFormulaire(id);
        if (c == null) return;
        try {
            dao.modifier(c);
            vider();
            charger();
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void supprimer() {
        int id = idSelectionne();
        if (id < 0) return;
        int reponse = JOptionPane.showConfirmDialog(this, "Supprimer ce client ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (reponse != JOptionPane.YES_OPTION) return;
        try {
            dao.supprimer(id);
            vider();
            charger();
        } catch (SQLIntegrityConstraintViolationException ex) {
            erreur("Impossible : ce client possède des colis.");
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private Client lireFormulaire(int id) {
        String nom = tfNom.getText().trim();
        String prenom = tfPrenom.getText().trim();
        String tel = tfTelephone.getText().trim();
        String adresse = tfAdresse.getText().trim();
        if (Validator.estVide(nom) || Validator.estVide(prenom) || Validator.estVide(adresse)) {
            erreur("Tous les champs sont obligatoires.");
            return null;
        }
        if (!Validator.telephoneValide(tel)) {
            erreur("Téléphone invalide (8 à 15 chiffres).");
            return null;
        }
        return new Client(id, nom, prenom, tel, adresse);
    }

    private int idSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            erreur("Sélectionnez un client dans le tableau.");
            return -1;
        }
        return (int) modele.getValueAt(ligne, 0);
    }

    private void afficherSelection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) return;
        tfNom.setText((String) modele.getValueAt(ligne, 1));
        tfPrenom.setText((String) modele.getValueAt(ligne, 2));
        tfTelephone.setText((String) modele.getValueAt(ligne, 3));
        tfAdresse.setText((String) modele.getValueAt(ligne, 4));
    }

    private void vider() {
        tfNom.setText("");
        tfPrenom.setText("");
        tfTelephone.setText("");
        tfAdresse.setText("");
        table.clearSelection();
    }

    @Override
    public void actualiser() {
        charger();
    }
}
