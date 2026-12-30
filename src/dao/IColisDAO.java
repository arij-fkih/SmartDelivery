package dao;

import java.sql.SQLException;
import java.util.List;
import model.Colis;

public interface IColisDAO {
    boolean ajouter(Colis c) throws SQLException;
    boolean modifier(Colis c) throws SQLException;
    boolean supprimer(int id) throws SQLException;
    List<Colis> rechercher(String motCle) throws SQLException;
}
