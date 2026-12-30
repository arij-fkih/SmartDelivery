package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.StatutLivraison;

public class StatistiqueDAOImpl implements IStatistiqueDAO {
    private final Connection connection;

    public StatistiqueDAOImpl(Connection connection) { this.connection = connection; }

    @Override
    public int[] indicateurs() throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM colis), "
                + "(SELECT COUNT(*) FROM livraison WHERE statut = 'EN_ATTENTE'), "
                + "(SELECT COUNT(*) FROM livraison WHERE statut = 'EN_COURS'), "
                + "(SELECT COUNT(*) FROM livraison WHERE statut = 'LIVREE'), "
                + "(SELECT COUNT(*) FROM livraison WHERE date_prevue = CURDATE())";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4), rs.getInt(5)};
        }
    }

    @Override
    public List<Object[]> parStatut(LocalDate debut, LocalDate fin) throws SQLException {
        List<Object[]> liste = new ArrayList<>();
        try (PreparedStatement ps = preparer("SELECT statut, COUNT(*) FROM livraison "
                + "WHERE date_prevue BETWEEN ? AND ? GROUP BY statut ORDER BY statut", debut, fin);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Object[]{StatutLivraison.valueOf(rs.getString(1)), rs.getInt(2)});
            }
        }
        return liste;
    }

    @Override
    public List<Object[]> parLivreur(LocalDate debut, LocalDate fin) throws SQLException {
        List<Object[]> liste = new ArrayList<>();
        try (PreparedStatement ps = preparer("SELECT v.nom, COUNT(*), "
                + "SUM(CASE WHEN l.statut = 'LIVREE' THEN 1 ELSE 0 END), "
                + "SUM(CASE WHEN l.statut = 'ECHOUEE' THEN 1 ELSE 0 END) "
                + "FROM livraison l JOIN livreur v ON l.livreur_id = v.id "
                + "WHERE l.date_prevue BETWEEN ? AND ? GROUP BY v.id, v.nom ORDER BY COUNT(*) DESC", debut, fin);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getInt(3), rs.getInt(4)});
            }
        }
        return liste;
    }

    @Override
    public Double[] performances(LocalDate debut, LocalDate fin) throws SQLException {
        String sql = "SELECT 100 * SUM(CASE WHEN l.statut = 'LIVREE' THEN 1 ELSE 0 END) "
                + "/ NULLIF(SUM(CASE WHEN l.statut IN ('LIVREE','ECHOUEE') THEN 1 ELSE 0 END), 0), "
                + "AVG(CASE WHEN l.statut = 'LIVREE' THEN DATEDIFF(l.date_livraison, c.date_expedition) END) "
                + "FROM livraison l JOIN colis c ON l.colis_id = c.id WHERE l.date_prevue BETWEEN ? AND ?";
        try (PreparedStatement ps = preparer(sql, debut, fin); ResultSet rs = ps.executeQuery()) {
            rs.next();
            Double taux = rs.getDouble(1);
            if (rs.wasNull()) taux = null;
            Double delai = rs.getDouble(2);
            if (rs.wasNull()) delai = null;
            return new Double[]{taux, delai};
        }
    }

    private PreparedStatement preparer(String sql, LocalDate debut, LocalDate fin) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        ps.setDate(1, Date.valueOf(debut));
        ps.setDate(2, Date.valueOf(fin));
        return ps;
    }
}
