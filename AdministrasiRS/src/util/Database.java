package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Koneksi MySQL via JDBC. Setiap pemanggilan membuat koneksi baru, sehingga
 * aman dipakai dari thread SwingWorker. Tutup dengan try-with-resources.
 * Sesuaikan USER dan PASSWORD dengan MySQL di komputer masing-masing.
 */
public class Database {
    private static final String URL =
            "jdbc:mysql://localhost:3306/rs_rawat_inap?useSSL=false&serverTimezone=Asia/Makassar";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Database() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    //Pekerjaan yang dijalankan di dalam satu transaksi, memakai koneksi yang diberikan
    @FunctionalInterface
    public interface TugasTransaksi<T> {
        T jalankan(Connection c) throws SQLException;
    }

    /**
     * Menjalankan tugas dalam satu transaksi: commit jika berhasil,
     * rollback jika terjadi SQLException atau RuntimeException (termasuk
     * pelanggaran aturan bisnis), lalu exception dilempar ulang ke pemanggil.
     */
    public static <T> T dalamTransaksi(TugasTransaksi<T> tugas) throws SQLException {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                T hasil = tugas.jalankan(c);
                c.commit();
                return hasil;
            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                throw e;
            }
        }
    }
}
