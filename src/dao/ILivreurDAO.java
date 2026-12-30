package dao;

import java.sql.SQLException;
import java.util.List;
import model.Livreur;

public interface ILivreurDAO {
    boolean ajouter(Livreur l) throws SQLException;
    boolean modifier(Livreur l) throws SQLException;
    boolean supprimer(int id) throws SQLException;
    List<Livreur> rechercher(String motCle) throws SQLException;
}
