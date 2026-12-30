package ui;

import dao.ILivreurDAO;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Livreur;
import util.Validator;

public class LivreurPanel extends Ecran {
    private final ILivreurDAO dao;
    private final JTextField tfMatricule = new JTextField();
    private final JTextField tfNom = new JTextField();
    private final JTextField tfTelephone = new JTextField();
    private final JTextField tfZone = new JTextField();
    private final JTextField tfRecherche = new JTextField(20);
    private final DefaultTableModel modele = modele("Matricule", "Nom", "Téléphone", "Zone");
    private final JTable table = new JTable(modele);
    private List<Livreur> liste = new ArrayList<>();

    public LivreurPanel(ILivreurDAO dao) {
        super("Livreurs");
        this.dao = dao;
        for (JTextField tf : new JTextField[]{tfMatricule, tfNom, tfTelephone, tfZone, tfRecherche}) {
            Theme.champ(tf);
        }
        JPanel formulaire = Theme.carte(new GridLayout(2, 4, 12, 10));
        formulaire.add(Theme.etiquette("Matricule"));
        formulaire.add(tfMatricule);
        formulaire.add(Theme.etiquette("Nom"));
        formulaire.add(tfNom);
        formulaire.add(Theme.etiquette("Téléphone"));
        formulaire.add(tfTelephone);
        formulaire.add(Theme.etiquette("Zone"));
        formulaire.add(tfZone);

        JButton ajouter = Theme.bouton("Ajouter", Theme.PRINCIPAL);
        JButton modifier = Theme.bouton("Modifier", Theme.SOMBRE);
        JButton supprimer = Theme.bouton("Supprimer", Theme.DANGER);
        JButton vider = Theme.bouton("Vider", Theme.NEUTRE);
        JButton chercher = Theme.bouton("Rechercher", Theme.PRINCIPAL);

        add(pile(titre("Gestion des livreurs"), formulaire,
                ligne(FlowLayout.LEFT, ajouter, modifier, supprimer, vider),
                ligne(FlowLayout.LEFT, Theme.etiquette("Matricule, nom ou zone"), tfRecherche, chercher)),
                BorderLayout.NORTH);
        add(defilant(table), BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> afficherSelection());
        ajouter.addActionListener(e -> enregistrer(false));
        modifier.addActionListener(e -> enregistrer(true));
        supprimer.addActionListener(e -> supprimer());
        vider.addActionListener(e -> vider());
        chercher.addActionListener(e -> actualiser());
        tfRecherche.addActionListener(e -> actualiser());
        actualiser();
    }

    @Override
    public void actualiser() {
        try {
            liste = dao.rechercher(tfRecherche.getText().trim());
            modele.setRowCount(0);
            for (Livreur l : liste) {
                modele.addRow(new Object[]{l.getMatricule(), l.getNom(), l.getTelephone(), l.getZone()});
            }
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void enregistrer(boolean modification) {
        int ligne = table.getSelectedRow();
        if (modification && ligne < 0) {
            erreur("Sélectionnez un livreur.");
            return;
        }
        String matricule = tfMatricule.getText().trim();
        String nom = tfNom.getText().trim();
        String tel = tfTelephone.getText().trim();
        String zone = tfZone.getText().trim();
        if (Validator.estVide(matricule) || Validator.estVide(nom) || Validator.estVide(zone)) {
            erreur("Tous les champs sont obligatoires.");
            return;
        }
        if (!Validator.telephoneValide(tel)) {
            erreur("Téléphone invalide (8 à 15 chiffres).");
            return;
        }
        Livreur l = new Livreur(modification ? liste.get(ligne).getId() : 0, matricule, nom, tel, zone);
        try {
            if (modification) dao.modifier(l);
            else dao.ajouter(l);
            vider();
            actualiser();
        } catch (SQLIntegrityConstraintViolationException ex) {
            erreur("Ce matricule existe déjà.");
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            erreur("Sélectionnez un livreur.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Supprimer ce livreur ?", "Confirmation",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.supprimer(liste.get(ligne).getId());
            vider();
            actualiser();
        } catch (SQLIntegrityConstraintViolationException ex) {
            erreur("Impossible : ce livreur a des livraisons.");
        } catch (SQLException ex) {
            erreur(ex.getMessage());
        }
    }

    private void afficherSelection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) return;
        Livreur l = liste.get(ligne);
        tfMatricule.setText(l.getMatricule());
        tfNom.setText(l.getNom());
        tfTelephone.setText(l.getTelephone());
        tfZone.setText(l.getZone());
    }

    private void vider() {
        for (JTextField tf : new JTextField[]{tfMatricule, tfNom, tfTelephone, tfZone}) tf.setText("");
        table.clearSelection();
    }
}
