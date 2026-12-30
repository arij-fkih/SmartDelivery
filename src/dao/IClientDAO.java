package dao;

import java.sql.SQLException;
import java.util.List;
import model.Client;

public interface IClientDAO {
    boolean ajouter(Client c) throws SQLException;
    boolean modifier(Client c) throws SQLException;
    boolean supprimer(int id) throws SQLException;
    List<Client> rechercher(String motCle) throws SQLException;
}
