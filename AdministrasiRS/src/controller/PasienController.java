
package controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Pasien;
import util.Database;

public class PasienController {

    // Menambahkan data pasien
    public boolean tambah(Pasien p) {
        String sql = "INSERT INTO pasien "
                   + "(nama, nik, no_hp, alamat, jenis_kelamin, tanggal_lahir) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            isiParameter(ps, p);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalStateException(
                    "NIK " + p.getNik() + " sudah terdaftar.", e
                );
            }

            throw new RuntimeException(
                "Gagal menambah pasien: " + e.getMessage(), e
            );
        }
    }

    // Mengubah data pasien
    public boolean ubah(Pasien p) {
        String sql = "UPDATE pasien SET "
                   + "nama=?, nik=?, no_hp=?, alamat=?, "
                   + "jenis_kelamin=?, tanggal_lahir=? "
                   + "WHERE id=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            isiParameter(ps, p);
            ps.setInt(7, p.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalStateException(
                    "NIK " + p.getNik() + " sudah dipakai pasien lain.", e
                );
            }

            throw new RuntimeException(
                "Gagal mengubah pasien: " + e.getMessage(), e
            );
        }
    }

    // Menghapus data pasien
    public boolean hapus(int id) {
        String sql = "DELETE FROM pasien WHERE id=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new IllegalStateException(
                    "Pasien tidak dapat dihapus karena sudah memiliki "
                    + "riwayat rawat inap.", e
                );
            }

            throw new RuntimeException(
                "Gagal menghapus pasien: " + e.getMessage(), e
            );
        }
    }

    // Menampilkan seluruh data pasien
    public List<Pasien> getAll() {
        return query(
            "SELECT * FROM pasien ORDER BY nama", null
        );
    }

    // Mencari pasien berdasarkan nama atau NIK
    public List<Pasien> cari(String keyword) {
        return query(
            "SELECT * FROM pasien "
            + "WHERE nama LIKE ? OR nik LIKE ? ORDER BY nama",
            keyword
        );
    }

    // Menampilkan pasien yang belum menjalani rawat inap
    public List<Pasien> getBelumDirawat() {
        String sql = "SELECT * FROM pasien WHERE id NOT IN "
                   + "(SELECT id_pasien FROM riwayat_rawat_inap "
                   + "WHERE status='Dirawat') ORDER BY nama";

        return query(sql, null);
    }

    // Mengambil data pasien dari database
    private List<Pasien> query(String sql, String keyword) {
        List<Pasien> hasil = new ArrayList<>();

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            if (keyword != null) {
                String pola = "%" + keyword + "%";

                ps.setString(1, pola);
                ps.setString(2, pola);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Date lahir = rs.getDate("tanggal_lahir");

                    Pasien pasien = new Pasien(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        rs.getString("nik"),
                        rs.getString("alamat"),
                        rs.getString("jenis_kelamin"),
                        lahir != null ? lahir.toLocalDate() : null
                    );

                    hasil.add(pasien);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal membaca data pasien: " + e.getMessage(), e
            );
        }

        return hasil;
    }

    // Mengisi parameter untuk tambah dan ubah pasien
    private void isiParameter(
        PreparedStatement ps, Pasien p
    ) throws SQLException {

        ps.setString(1, p.getNama());
        ps.setString(2, p.getNik());
        ps.setString(3, p.getNoHp());
        ps.setString(4, p.getAlamat());
        ps.setString(5, p.getJenisKelamin());

        ps.setDate(6,p.getTanggalLahir() != null ? Date.valueOf(p.getTanggalLahir()): null);
    }
}
