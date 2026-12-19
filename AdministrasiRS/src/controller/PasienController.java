
package controller;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Pasien;
import model.Ruangan;
import util.Database;

public class PasienController {

    private static final String SELECT_PASIEN =
            "SELECT p.*, "
            + "(SELECT rm.nomor_ruangan FROM riwayat_rawat_inap rw "
            + " JOIN ruangan rm ON rw.id_ruangan = rm.id "
            + " WHERE rw.id_pasien = p.id AND rw.status = 'Dirawat' "
            + " ORDER BY rw.id DESC LIMIT 1) AS nomor_ruangan "
            + "FROM pasien p ";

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

    // Menambahkan pasien baru sekaligus mencatat tanggal masuk & ruangan awal (default IGD)
    public boolean tambahPasienMasuk(Pasien p, Ruangan ruangan, LocalDate tanggalMasuk) {
        try {
            return Database.dalamTransaksi(c -> {
                String sqlPasien = "INSERT INTO pasien "
                        + "(nama, nik, no_hp, alamat, jenis_kelamin, tanggal_lahir) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";

                int idPasien;
                try (PreparedStatement ps = c.prepareStatement(sqlPasien, Statement.RETURN_GENERATED_KEYS)) {
                    isiParameter(ps, p);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            return false;
                        }
                        idPasien = keys.getInt(1);
                    }
                }

                if (ruangan != null) {
                    int terisi = 0;
                    String sqlCek = "SELECT COUNT(*) FROM riwayat_rawat_inap WHERE id_ruangan=? AND status='Dirawat'";
                    try (PreparedStatement psCek = c.prepareStatement(sqlCek)) {
                        psCek.setInt(1, ruangan.getId());
                        try (ResultSet rs = psCek.executeQuery()) {
                            if (rs.next()) {
                                terisi = rs.getInt(1);
                            }
                        }
                    }

                    if (terisi >= ruangan.getKapasitas()) {
                        throw new IllegalStateException("Kapasitas ruangan " + ruangan.getNomorRuangan() + " sudah penuh!");
                    }

                    String sqlRiwayat = "INSERT INTO riwayat_rawat_inap "
                            + "(id_pasien, id_ruangan, tanggal_masuk, diagnosis, status, jenis_ruangan_snapshot, tarif_per_hari) "
                            + "VALUES (?, ?, ?, ?, 'Dirawat', ?, ?)";
                    try (PreparedStatement psRw = c.prepareStatement(sqlRiwayat)) {
                        psRw.setInt(1, idPasien);
                        psRw.setInt(2, ruangan.getId());
                        psRw.setDate(3, Date.valueOf(tanggalMasuk));
                        psRw.setString(4, "Penanganan Awal " + ruangan.getJenis());
                        psRw.setString(5, ruangan.getJenis());
                        psRw.setDouble(6, ruangan.getTarifPerHari());
                        psRw.executeUpdate();
                    }

                    if (terisi + 1 >= ruangan.getKapasitas()) {
                        try (PreparedStatement psUp = c.prepareStatement("UPDATE ruangan SET status='Terisi' WHERE id=?")) {
                            psUp.setInt(1, ruangan.getId());
                            psUp.executeUpdate();
                        }
                    }
                }

                return true;
            });
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalStateException("NIK " + p.getNik() + " sudah terdaftar.", e);
            }
            throw new RuntimeException("Gagal menambah pasien: " + e.getMessage(), e);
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
            SELECT_PASIEN + "ORDER BY p.nama", null
        );
    }

    // Mencari pasien berdasarkan nama atau NIK
    public List<Pasien> cari(String keyword) {
        return query(
            SELECT_PASIEN
            + "WHERE p.nama LIKE ? OR p.nik LIKE ? ORDER BY p.nama",
            keyword
        );
    }

    // Menampilkan pasien yang belum menjalani rawat inap
    public List<Pasien> getBelumDirawat() {
        String sql = SELECT_PASIEN + "WHERE p.id NOT IN "
                   + "(SELECT id_pasien FROM riwayat_rawat_inap "
                   + "WHERE status='Dirawat') ORDER BY p.nama";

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

                    String nomorRuangan = rs.getString("nomor_ruangan");
                    pasien.setRuangan(nomorRuangan != null ? nomorRuangan : "-");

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
