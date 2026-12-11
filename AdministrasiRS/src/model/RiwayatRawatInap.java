package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RiwayatRawatInap {
    private int id;
    private int idPasien;
    private String namaPasien;
    private int idRuangan;
    private String nomorRuangan;
    private Integer idDokter;
    private String namaDokter;
    private LocalDate tanggalMasuk;
    private LocalDate tanggalKeluar;
    private String diagnosis;
    private String status;
    private String jenisRuanganSnapshot;
    private BigDecimal tarifPerHari;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdPasien() { return idPasien; }
    public void setIdPasien(int idPasien) { this.idPasien = idPasien; }

    public String getNamaPasien() { return namaPasien; }
    public void setNamaPasien(String namaPasien) { this.namaPasien = namaPasien; }

    public int getIdRuangan() { return idRuangan; }
    public void setIdRuangan(int idRuangan) { this.idRuangan = idRuangan; }

    public String getNomorRuangan() { return nomorRuangan; }
    public void setNomorRuangan(String nomorRuangan) { this.nomorRuangan = nomorRuangan; }

    public Integer getIdDokter() { return idDokter; }
    public void setIdDokter(Integer idDokter) { this.idDokter = idDokter; }

    public String getNamaDokter() { return namaDokter; }
    public void setNamaDokter(String namaDokter) { this.namaDokter = namaDokter; }

    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public void setTanggalMasuk(LocalDate tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }

    public LocalDate getTanggalKeluar() { return tanggalKeluar; }
    public void setTanggalKeluar(LocalDate tanggalKeluar) { this.tanggalKeluar = tanggalKeluar; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getJenisRuanganSnapshot() { return jenisRuanganSnapshot; }
    public void setJenisRuanganSnapshot(String jenisRuanganSnapshot) {
        this.jenisRuanganSnapshot = jenisRuanganSnapshot;
    }

    public BigDecimal getTarifPerHari() { return tarifPerHari; }
    public void setTarifPerHari(BigDecimal tarifPerHari) { this.tarifPerHari = tarifPerHari; }
}