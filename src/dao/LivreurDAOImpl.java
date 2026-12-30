package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Livreur;

public class LivreurDAOImpl implements ILivreurDAO {
    private final Connection connection;

    public LivreurDAOImpl(Connection connection) { this.connection = connection; }

    @Override
    public boolean ajouter(Livreur l) throws SQLException {
        String sql = "INSERT INTO livreur (matricule, nom, telephone, zone) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplir(ps, l);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean modifier(Livreur l) throws SQLException {
        String sql = "UPDATE livreur SET matricule = ?, nom = ?, telephone = ?, zone = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            remplir(ps, l);
            ps.setInt(5, l.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM livreur WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Livreur> rechercher(String motCle) throws SQLException {
        String sql = "SELECT * FROM livreur WHERE matricule LIKE ? OR nom LIKE ? OR zone LIKE ? ORDER BY nom";
        List<Livreur> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) ps.setString(i, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Livreur(rs.getInt("id"), rs.getString("matricule"),
                            rs.getString("nom"), rs.getString("telephone"), rs.getString("zone")));
                }
            }
        }
        return liste;
    }

    private void remplir(PreparedStatement ps, Livreur l) throws SQLException {
        ps.setString(1, l.getMatricule());
        ps.setString(2, l.getNom());
        ps.setString(3, l.getTelephone());
        ps.setString(4, l.getZone());
    }
}
