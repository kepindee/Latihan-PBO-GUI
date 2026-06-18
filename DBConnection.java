import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection {
    public Connection getConnection() {
        Connection con = null;
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost/pbo", "root", "");
            // JOptionPane.showMessageDialog(null, "Koneksi Sukses");
            return con;
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(FormNilaiMhs.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }
}
