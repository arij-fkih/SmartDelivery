package ui;

import dao.IClientDAO;
import dao.IColisDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Client;
import model.Colis;
import util.Validator;

public class ColisPanel extends Ecran {
    private final IColisDAO colisDAO;
    private final IClientDAO clientDAO;
    private final JTextField tfReference = new JTextField();
    private final JTextField tfPoids = new JTextField();
    private final JTextField tfDestination = new JTextField();
    private final JTextField tfDate = new JTextField();
    private final JComboBox<Client> cbClient = new JComboBox<>();
    private final JTextField tfRecherche = new JTextField(20);
    private List<Colis> colisAffiches = new ArrayList<>();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Référence", "Poids (kg)", "Destination", "Expédition", "Client"}, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) { return false; }
    };
    private final JTable table = new JTable(modele);

    public ColisPanel(IColisDAO colisDAO, IClientDAO clientDAO) {
        super("Colis");
        this.colisDAO = colisDAO;
        this.clientDAO = clientDAO;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Gestion des colis");
        titre.setFont(Theme.TITRE);
        titre.setForeground(Theme.SOMBRE);

        for (JTextField tf : new JTextField[]{tfReference, tfPoids, tfDestination, tfDate, tfRecherche}) {
            Theme.champ(tf);
        }
        cbClient.setFont(Theme.TEXTE);
        cbClient.setBackground(Color.WHITE);

        JPanel formulaire = Theme.carte(new GridLayout(3, 4, 12, 10));
        formulaire.add(Theme.etiquette("Référence"));
        formulaire.add(tfReference);
        formulaire.add(Theme.etiquette("Poids (kg)"));
        formulaire.add(tfPoids);
        formulaire.add(Theme.etiquette("Destination"));
        formulaire.add(tfDestination);
        formulaire.add(Theme.etiquette("Expédition (AAAA-MM-JJ)"));
        formulaire.add(tfDate);
        formulaire.add(Theme.etiquette("Client"));
        formulaire.add(cbClient);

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
        recherche.add(Theme.etiquette("Référence ou destination"));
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
        btnAjouter.addActionListener(e -> enregistrer(false));
        btnModifier.addActionListener(e -> enregistrer(true));
        btnSupprimer.addActionListener(e -> supprimer());
        btnVider.addActionListener(e -> vider());
        btnRechercher.addActionListener(e -> charger());
        tfRecherche.addActionListener(e -> charger());

        actualiser();
    }

    // Recharge la liste des clients et le tableau (appelé à l'ouverture de l'écran)
    @Override
    public void actualiser() {
        try {
            cbClient.removeAllItems();
            for (Client c : clientDAO.rechercher("")) {
                cbClient.addItem(c);
            }
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
        charger();
        vider();
    }

    private void charger() {
        try {
            colisAffiches = colisDAO.rechercher(tfRecherche.getText().trim());
            modele.setRowCount(0);
            for (Colis c : colisAffiches) {
                modele.addRow(new Object[]{c.getReference(), c.getPoids(), c.getDestination(),
                        c.getDateExpedition(), c.getClientNom()});
            }
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void enregistrer(boolean modification) {
        int id = 0;
        if (modification) {
            Colis selection = selection();
            if (selection == null) return;
            id = selection.getId();
        }
        Colis c = lireFormulaire(id);
        if (c == null) return;
        try {
            if (modification) {
                colisDAO.modifier(c);
            } else {
                colisDAO.ajouter(c);
            }
            charger();
            vider();
        } catch (SQLIntegrityConstraintViolationException ex) {
            erreur(ex.getErrorCode() == 1062 ? "Cette référence existe déjà." : ex.getMessage());
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void supprimer() {
        Colis c = selection();
        if (c == null) return;
        int reponse = JOptionPane.showConfirmDialog(this, "Supprimer le colis " + c.getReference() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (reponse != JOptionPane.YES_OPTION) return;
        try {
            colisDAO.supprimer(c.getId());
            charger();
            vider();
        } catch (SQLIntegrityConstraintViolationException ex) {
            erreur("Impossible : ce colis possède des livraisons.");
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private Colis lireFormulaire(int id) {
        String reference = tfReference.getText().trim();
        String destination = tfDestination.getText().trim();
        Client client = (Client) cbClient.getSelectedItem();
        if (Validator.estVide(reference) || Validator.estVide(destination) || client == null) {
            erreur("Référence, destination et client sont obligatoires.");
            return null;
        }
        BigDecimal poids;
        try {
            poids = new BigDecimal(tfPoids.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            erreur("Le poids doit être un nombre.");
            return null;
        }
        if (poids.compareTo(new BigDecimal("0.01")) < 0 || poids.compareTo(new BigDecimal("9999.99")) > 0) {
            erreur("Le poids doit être compris entre 0,01 et 9999,99 kg.");
            return null;
        }
        LocalDate date;
        try {
            date = LocalDate.parse(tfDate.getText().trim());
        } catch (DateTimeParseException ex) {
            erreur("Date invalide, format attendu : AAAA-MM-JJ.");
            return null;
        }
        return new Colis(id, reference, poids, destination, date, client.getId(), null);
    }

    private Colis selection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            erreur("Sélectionnez un colis dans le tableau.");
            return null;
        }
        return colisAffiches.get(ligne);
    }

    private void afficherSelection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) return;
        Colis c = colisAffiches.get(ligne);
        tfReference.setText(c.getReference());
        tfPoids.setText(c.getPoids().toString());
        tfDestination.setText(c.getDestination());
        tfDate.setText(c.getDateExpedition().toString());
        for (int i = 0; i < cbClient.getItemCount(); i++) {
            if (cbClient.getItemAt(i).getId() == c.getClientId()) {
                cbClient.setSelectedIndex(i);
            }
        }
    }

    private void vider() {
        tfReference.setText("");
        tfPoids.setText("");
        tfDestination.setText("");
        tfDate.setText(LocalDate.now().toString());
        cbClient.setSelectedIndex(-1);
        table.clearSelection();
    }
}
