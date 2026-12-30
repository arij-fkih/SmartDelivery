import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import ui.MainFrame;
import util.DatabaseManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Connection connection = DatabaseManager.getConnection();
                new MainFrame(connection).setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(),
                        "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
