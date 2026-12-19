package model;

public abstract class Ruangan {
    private int id;
    private String nomorRuangan;
    private String jenis;
    private double tarifPerHari;
    private int kapasitas;
    private int jumlahTerisi;
    private String status;
    private String keterangan;

    public Ruangan(int id, String nomorRuangan, String jenis, double tarifPerHari, int kapasitas, String status, String keterangan) {
        this.id = id;
        this.nomorRuangan = nomorRuangan;
        this.jenis = jenis;
        this.tarifPerHari = tarifPerHari;
        this.kapasitas = kapasitas;
        this.status = status;
        this.keterangan = keterangan;
    }

    public Ruangan(int id, String nomorRuangan, String jenis, double tarifPerHari, String status, String keterangan) {
        this(id, nomorRuangan, jenis, tarifPerHari, 1, status, keterangan);
    }

    public Ruangan(String nomorRuangan, String jenis, double tarifPerHari, String status, String keterangan) {
        this(0, nomorRuangan, jenis, tarifPerHari, 1, status, keterangan);
    }

    public abstract String getFasilitas();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomorRuangan() { return nomorRuangan; }
    public void setNomorRuangan(String nomorRuangan) { this.nomorRuangan = nomorRuangan; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public double getTarifPerHari() { return tarifPerHari; }
    public void setTarifPerHari(double tarifPerHari) { this.tarifPerHari = tarifPerHari; }

    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) { this.kapasitas = kapasitas; }

    public int getJumlahTerisi() { return jumlahTerisi; }
    public void setJumlahTerisi(int jumlahTerisi) { this.jumlahTerisi = jumlahTerisi; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public boolean isKosong() {
        return "Kosong".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return nomorRuangan + " - " + jenis + " (Terisi " + jumlahTerisi + "/" + kapasitas + ")";
    }
}