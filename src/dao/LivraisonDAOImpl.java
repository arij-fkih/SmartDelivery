package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.HistoriqueStatut;
import model.Livraison;
import model.StatutLivraison;

public class LivraisonDAOImpl implements ILivraisonDAO {
    private final Connection connection;

    public LivraisonDAOImpl(Connection connection) { this.connection = connection; }

    // Transaction : livraison + première ligne d'historique
    @Override
    public void creer(int colisId, int livreurId, LocalDate datePrevue) throws SQLException {
        connection.setAutoCommit(false);
        try {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT date_expedition FROM colis WHERE id = ? FOR UPDATE")) {
                ps.setInt(1, colisId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Colis introuvable.");
                    if (datePrevue.isBefore(rs.getDate(1).toLocalDate())) {
                        throw new SQLException("La date prévue précède la date d'expédition.");
                    }
                }
            }
            // Une nouvelle livraison n'est permise que si les précédentes ont échoué
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT COUNT(*) FROM livraison WHERE colis_id = ? AND statut <> 'ECHOUEE'")) {
                ps.setInt(1, colisId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        throw new SQLException("Ce colis a déjà une livraison active ou réussie.");
                    }
                }
            }
            int id;
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO livraison (colis_id, livreur_id, date_prevue) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, colisId);
                ps.setInt(2, livreurId);
                ps.setDate(3, Date.valueOf(datePrevue));
                ps.executeUpdate();
                try (ResultSet cles = ps.getGeneratedKeys()) {
                    cles.next();
                    id = cles.getInt(1);
                }
            }
            historiser(id, StatutLivraison.EN_ATTENTE);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // Transaction : vérification, mise à jour du statut et historique
    @Override
    public void changerStatut(int livraisonId, StatutLivraison nouveau) throws SQLException {
        connection.setAutoCommit(false);
        try {
            StatutLivraison actuel;
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT statut FROM livraison WHERE id = ? FOR UPDATE")) {
                ps.setInt(1, livraisonId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Livraison introuvable.");
                    actuel = StatutLivraison.valueOf(rs.getString(1));
                }
            }
            if (!actuel.peutPasserA(nouveau)) {
                throw new SQLException("Transition interdite : " + actuel + " vers " + nouveau + ".");
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE livraison SET statut = ?, date_livraison = "
                    + "CASE WHEN ? = 'LIVREE' THEN NOW() ELSE NULL END WHERE id = ?")) {
                ps.setString(1, nouveau.name());
                ps.setString(2, nouveau.name());
                ps.setInt(3, livraisonId);
                ps.executeUpdate();
            }
            historiser(livraisonId, nouveau);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private void historiser(int livraisonId, StatutLivraison statut) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO historique_statut (livraison_id, statut) VALUES (?, ?)")) {
            ps.setInt(1, livraisonId);
            ps.setString(2, statut.name());
            ps.executeUpdate();
        }
    }

    // Jointure livraison - colis - livreur
    @Override
    public List<Livraison> rechercher(String motCle) throws SQLException {
        String sql = "SELECT l.*, c.reference, v.nom AS livreur FROM livraison l "
                + "JOIN colis c ON l.colis_id = c.id JOIN livreur v ON l.livreur_id = v.id "
                + "WHERE c.reference LIKE ? OR v.nom LIKE ? ORDER BY l.date_prevue DESC, l.id DESC";
        List<Livraison> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + motCle + "%");
            ps.setString(2, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp fin = rs.getTimestamp("date_livraison");
                    liste.add(new Livraison(rs.getInt("id"), rs.getString("reference"),
                            rs.getString("livreur"), rs.getDate("date_prevue").toLocalDate(),
                            fin == null ? null : fin.toLocalDateTime(),
                            StatutLivraison.valueOf(rs.getString("statut"))));
                }
            }
        }
        return liste;
    }

    @Override
    public List<HistoriqueStatut> historique(int livraisonId) throws SQLException {
        List<HistoriqueStatut> liste = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT statut, date_changement FROM historique_statut WHERE livraison_id = ? ORDER BY id")) {
            ps.setInt(1, livraisonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new HistoriqueStatut(StatutLivraison.valueOf(rs.getString(1)),
                            rs.getTimestamp(2).toLocalDateTime()));
                }
            }
        }
        return liste;
    }
}
