
package app;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.Database;
import util.Tampilan;
import view.Dashboard;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> mulai());
    }

    private static void mulai() {

        aturTampilan();

        try {
            // Mengecek koneksi database
            try (Connection koneksi = Database.getConnection()) {

                if (koneksi == null || !koneksi.isValid(3)) {
                    throw new Exception("Koneksi database tidak valid!");
                }

                perbaruiDatabaseIGD(koneksi);
            }

            // Jika koneksi berhasil, buka Dashboard
            Dashboard dashboard = new Dashboard();
            dashboard.setLocationRelativeTo(null);
            dashboard.setVisible(true);

        } catch (Exception ex) {

            Tampilan.error(
                null,
                "Tidak dapat terhubung ke database!\n\n"
                + "Pastikan:\n"
                + "1. MySQL di XAMPP sudah berjalan.\n"
                + "2. Database rs_rawat_inap sudah dibuat.\n"
                + "3. Pengaturan Database.java sudah benar.\n\n"
                + "Detail error: " + ex.getMessage()
            );

            System.exit(1);
        }
    }

    private static void aturTampilan() {

        try {
            for (UIManager.LookAndFeelInfo info :
                    UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }

        } catch (Exception e) {
            System.out.println("Gagal mengatur tampilan: " + e.getMessage());
        }
    }

    private static void perbaruiDatabaseIGD(Connection koneksi) throws SQLException {
        try (Statement st = koneksi.createStatement()) {
            try {
                st.executeUpdate("ALTER TABLE ruangan ADD COLUMN kapasitas INT NOT NULL DEFAULT 1 AFTER tarif_per_hari");
            } catch (SQLException ignored) {
                // Kolom kapasitas sudah ada
            }
            st.executeUpdate(
                "INSERT IGNORE INTO ruangan (nomor_ruangan, jenis, tarif_per_hari, kapasitas, status) "
                + "VALUES ('IGD-01', 'IGD', 250000, 12, 'Kosong')"
            );
        }
    }
}
