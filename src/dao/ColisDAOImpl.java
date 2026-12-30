package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Colis;

public class ColisDAOImpl implements IColisDAO {
    private final Connection connection;

    public ColisDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public boolean ajouter(Colis c) throws SQLException {
        String sql = "INSERT INTO colis (reference, poids, destination, date_expedition, client_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplir(ps, c);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Colis c) throws SQLException {
        String sql = "UPDATE colis SET reference = ?, poids = ?, destination = ?, "
                + "date_expedition = ?, client_id = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplir(ps, c);
            ps.setInt(6, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM colis WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Jointure colis - client, recherche par référence ou destination
    @Override
    public List<Colis> rechercher(String motCle) throws SQLException {
        String sql = "SELECT co.*, CONCAT(cl.nom, ' ', cl.prenom) AS client_nom "
                + "FROM colis co JOIN client cl ON co.client_id = cl.id "
                + "WHERE co.reference LIKE ? OR co.destination LIKE ? "
                + "ORDER BY co.date_expedition DESC, co.reference";
        List<Colis> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + motCle + "%");
            ps.setString(2, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Colis(rs.getInt("id"), rs.getString("reference"),
                            rs.getBigDecimal("poids"), rs.getString("destination"),
                            rs.getDate("date_expedition").toLocalDate(),
                            rs.getInt("client_id"), rs.getString("client_nom")));
                }
            }
        }
        return liste;
    }

    private void remplir(PreparedStatement ps, Colis c) throws SQLException {
        ps.setString(1, c.getReference());
        ps.setBigDecimal(2, c.getPoids());
        ps.setString(3, c.getDestination());
        ps.setDate(4, Date.valueOf(c.getDateExpedition()));
        ps.setInt(5, c.getClientId());
    }
}
