package app;

import java.sql.Connection;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.Database;
import util.Tampilan;
import view.Dashboard;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::mulai);
    }

    private static void mulai() {
        aturTampilan();
        // Sementara langsung uji koneksi tanpa ProsesBackground
        try (Connection c = Database.getConnection()) {
            c.isValid(3);
            new Dashboard().setVisible(true);
        } catch (Exception ex) {
            Tampilan.error(null, "Tidak dapat terhubung ke database.\n"
                    + "Pastikan MySQL berjalan, database sudah dibuat (rs_rawat_inap.sql), "
                    + "dan pengaturan di util/Database.java sudah benar.\n\n"
                    + "Detail: " + ex.getMessage());
            System.exit(1);
        }
    }

    private static void aturTampilan() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // gunakan tampilan bawaan
        }
    }
}
