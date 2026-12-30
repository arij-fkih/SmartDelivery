package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Client;

public class ClientDAOImpl implements IClientDAO {
    private final Connection connection;

    public ClientDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public boolean ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO client (nom, prenom, telephone, adresse) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplir(ps, c);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Client c) throws SQLException {
        String sql = "UPDATE client SET nom = ?, prenom = ?, telephone = ?, adresse = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplir(ps, c);
            ps.setInt(5, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM client WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Recherche par nom ou téléphone ; un mot-clé vide retourne tous les clients
    @Override
    public List<Client> rechercher(String motCle) throws SQLException {
        String sql = "SELECT * FROM client WHERE nom LIKE ? OR telephone LIKE ? ORDER BY nom, prenom";
        List<Client> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + motCle + "%");
            ps.setString(2, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Client(rs.getInt("id"), rs.getString("nom"),
                            rs.getString("prenom"), rs.getString("telephone"),
                            rs.getString("adresse")));
                }
            }
        }
        return liste;
    }

    private void remplir(PreparedStatement ps, Client c) throws SQLException {
        ps.setString(1, c.getNom());
        ps.setString(2, c.getPrenom());
        ps.setString(3, c.getTelephone());
        ps.setString(4, c.getAdresse());
    }
}
