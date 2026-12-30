package ui;

import dao.*;
import java.awt.*;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final CardLayout cartes = new CardLayout();
    private final JPanel contenu = new JPanel(cartes);
    private final JPanel liste = new JPanel(new GridLayout(0, 1, 0, 6));
    private final List<JButton> boutons = new ArrayList<>();

    public MainFrame(Connection connection) {
        super("SmartDelivery");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        IClientDAO clients = new ClientDAOImpl(connection);
        IColisDAO colis = new ColisDAOImpl(connection);
        ILivreurDAO livreurs = new LivreurDAOImpl(connection);
        ILivraisonDAO livraisons = new LivraisonDAOImpl(connection);
        IStatistiqueDAO stats = new StatistiqueDAOImpl(connection);

        liste.setOpaque(false);
        JLabel logo = new JLabel("SmartDelivery");
        logo.setFont(Theme.TITRE);
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 6, 18, 0));
        liste.add(logo);

        ajouterEcran("Tableau de bord", new DashboardPanel(stats, livraisons));
        ajouterEcran("Clients", new ClientPanel(clients));
        ajouterEcran("Colis", new ColisPanel(colis, clients));
        ajouterEcran("Livreurs", new LivreurPanel(livreurs));
        ajouterEcran("Livraisons", new LivraisonPanel(livraisons, colis, livreurs));
        ajouterEcran("Statistiques", new StatistiquePanel(stats));
        boutons.get(0).setBackground(Theme.PRINCIPAL);

        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Theme.SOMBRE);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 12, 16, 12));
        menu.setPreferredSize(new Dimension(230, 0));
        menu.add(liste, BorderLayout.NORTH);
        JButton quitter = entree("Quitter");
        quitter.addActionListener(e -> System.exit(0));
        menu.add(quitter, BorderLayout.SOUTH);

        add(menu, BorderLayout.WEST);
        add(contenu, BorderLayout.CENTER);
    }

    private void ajouterEcran(String nom, JPanel ecran) {
        contenu.add(ecran, nom);
        JButton bouton = entree(nom);
        bouton.addActionListener(e -> {
            if (ecran instanceof Ecran) ((Ecran) ecran).actualiser();
            cartes.show(contenu, nom);
            for (JButton b : boutons) b.setBackground(Theme.SOMBRE);
            bouton.setBackground(Theme.PRINCIPAL);
        });
        boutons.add(bouton);
        liste.add(bouton);
    }

    private JButton entree(String texte) {
        JButton b = Theme.bouton(texte, Theme.SOMBRE);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        return b;
    }
}
