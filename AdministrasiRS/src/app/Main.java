package app;

import java.sql.Connection;
import java.util.concurrent.Callable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import thread.ProsesBackground;
import util.Database;
import util.Tampilan;
import view.Dashboard;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::mulai);
    }

    private static void mulai() {
        aturTampilan();
        // Uji koneksi database di background thread sebelum Dashboard dibuka.
        Callable<Boolean> ujiKoneksi = () -> {
            try (Connection c = Database.getConnection()) {
                return c.isValid(3);
            }
        };
        ProsesBackground.jalankan(ujiKoneksi,
                ok -> new Dashboard().setVisible(true),
                ex -> {
                    Tampilan.error(null, "Tidak dapat terhubung ke database.\n"
                            + "Pastikan MySQL berjalan, database sudah dibuat (database.sql), "
                            + "dan pengaturan di util/Database.java sudah benar.\n\n"
                            + "Detail: " + ex.getMessage());
                    System.exit(1);
                });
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
