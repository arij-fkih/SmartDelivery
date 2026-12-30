package dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.HistoriqueStatut;
import model.Livraison;
import model.StatutLivraison;

public interface ILivraisonDAO {
    void creer(int colisId, int livreurId, LocalDate datePrevue) throws SQLException;
    void changerStatut(int livraisonId, StatutLivraison nouveau) throws SQLException;
    List<Livraison> rechercher(String motCle) throws SQLException;
    List<HistoriqueStatut> historique(int livraisonId) throws SQLException;
}
