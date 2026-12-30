package dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface IStatistiqueDAO {
    // total colis, en attente, en cours, livrées, prévues aujourd'hui
    int[] indicateurs() throws SQLException;
    List<Object[]> parStatut(LocalDate debut, LocalDate fin) throws SQLException;
    List<Object[]> parLivreur(LocalDate debut, LocalDate fin) throws SQLException;
    // taux de réussite (%) et délai moyen (jours) ; null si aucune donnée
    Double[] performances(LocalDate debut, LocalDate fin) throws SQLException;
}
