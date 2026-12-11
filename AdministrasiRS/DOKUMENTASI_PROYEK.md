# Dokumentasi Keseluruhan Proyek — AdministrasiRS

Dokumen ini merangkum kondisi keseluruhan proyek **Sistem Administrasi Pelayanan Rawat Inap Rumah Sakit (`AdministrasiRS`)**, mulai dari lokasi file `Main`, jumlah total file, fungsi tiap file, alur jalannya program, struktur database, hingga cara menjalankannya.

---

## 1. Ringkasan Cepat Proyek

| Informasi | Detail |
|---|---|
| **Nama Proyek** | Sistem Administrasi Pelayanan Rawat Inap Rumah Sakit (`AdministrasiRS`) |
| **Bahasa & GUI** | Java (Java Swing, Look & Feel `Nimbus`) |
| **Database** | MySQL (`rs_rawat_inap`) via JDBC (`MySQL Connector/J`) |
| **Lokasi File `Main`** | `src/app/Main.java` (nama class lengkap: `app.Main`) |
| **Jumlah File Java Saat Ini** | **14 file `.java`** (tersebar di **7 package**) |
| **Target Total File Java Kelompok** | **40 file `.java`** (14 sudah ada, 26 menunggu penggabungan anggota lain) |
| **File Pendukung Lainnya** | `rs_rawat_inap.sql`, `README.md`, `.vscode/settings.json`, folder `lib/` (driver `.jar`), folder `bin/` (hasil `.class`) |

---

## 2. Di Mana File Utama (`Main`) dan Bagaimana Alur Mulainya?

- **Lokasi File**: `src/app/Main.java`
- **Package**: `app`
- **Method Utama**: `public static void main(String[] args)` (baris 12)

### Alur Eksekusi Saat Aplikasi Dijalankan
```mermaid
flowchart TD
    A["app.Main.main()"] --> B["SwingUtilities.invokeLater(Main::mulai)"]
    B --> C["aturTampilan() — Set tema Nimbus"]
    C --> D["Database.getConnection() — Uji koneksi MySQL"]
    D -- "Berhasil" --> E["Buka JFrame view.Dashboard"]
    D -- "Gagal" --> F["Tampilan.error() & System.exit(1)"]
    E --> G["Halaman Beranda (DashboardController -> model.Ringkasan)"]
    E --> H["Halaman Data Pasien (view.DataPasien -> PasienController)"]
    H --> I["Dialog Tambah/Ubah Pasien (view.FormPasien)"]
```

1. `Main.main()` menjalankan GUI di *Event Dispatch Thread* menggunakan `SwingUtilities.invokeLater(Main::mulai)`.
2. `aturTampilan()` mengaktifkan tema tampilan **Nimbus** bawaan Java Swing.
3. Program menguji koneksi ke database MySQL `rs_rawat_inap` melalui `util.Database.getConnection()`.
   - Jika **berhasil**, jendela utama `view.Dashboard` ditampilkan.
   - Jika **gagal**, dialog pesan error dari `util.Tampilan.error(...)` muncul lalu program berhenti.

---

## 3. Struktur Folder & Daftar Seluruh File Saat Ini

```text
AdministrasiRS/
├── .vscode/
│   └── settings.json                 # Konfigurasi path src, bin, dan lib/*.jar untuk VS Code
├── bin/                              # Folder output hasil kompilasi (.class)
├── lib/
│   └── mysql-connector-j-*.jar       # Driver JDBC MySQL
├── src/                              # 14 file source code Java (7 package)
│   ├── app/
│   │   └── Main.java                 # [1] Entry point utama aplikasi
│   ├── controller/
│   │   ├── DashboardController.java  # [2] Query ringkasan statistik dashboard
│   │   └── PasienController.java     # [3] CRUD & pencarian data pasien ke MySQL
│   ├── interfaces/
│   │   ├── CrudOperation.java        # [4] Interface generic operasi CRUD
│   │   └── Searchable.java           # [5] Interface generic fitur pencarian
│   ├── model/
│   │   ├── Orang.java                # [6] Abstract class induk (id, nama, noHp)
│   │   ├── Pasien.java               # [7] Model Pasien (turunan dari Orang)
│   │   └── Ringkasan.java            # [8] Model data angka statistik dashboard
│   ├── thread/
│   │   └── JamThread.java            # [9] Thread jam real-time (Runnable)
│   ├── util/
│   │   ├── Database.java             # [10] Koneksi JDBC MySQL & helper transaksi
│   │   └── Tampilan.java             # [11] Helper dialog pesan, format Rupiah & tanggal
│   └── view/
│       ├── Dashboard.java            # [12] JFrame utama + halaman Beranda + sidebar menu
│       ├── DataPasien.java           # [13] JPanel tabel, pencarian, & aksi data pasien
│       └── FormPasien.java           # [14] JDialog form tambah & ubah data pasien
├── DOKUMENTASI_PROYEK.md             # Dokumentasi keseluruhan proyek ini
├── README.md                         # Deskripsi proyek & rancangan struktur kelompok
└── rs_rawat_inap.sql                 # Script pembuatan database & 5 tabel MySQL
```

---

## 4. Penjelasan Detail Setiap File Java (14 File)

### A. Package `app` (1 File)
| File | Fungsi Utama |
|---|---|
| `src/app/Main.java` | Titik masuk utama aplikasi (`main`), mengatur Look & Feel Nimbus, menguji koneksi MySQL sebelum memunculkan `Dashboard`. |

### B. Package `controller` (2 File)
| File | Fungsi Utama |
|---|---|
| `src/controller/DashboardController.java` | Mengambil 6 angka ringkasan (`totalPasien`, `pasienDirawat`, `ruanganKosong`, `ruanganTerisi`, `totalDokter`, `totalObat`) dari database dalam satu query `SELECT`. |
| `src/controller/PasienController.java` | Mengelola query tabel `pasien`: `tambah`, `ubah`, `hapus`, `getAll`, `cari` (berdasarkan nama/NIK), dan `getBelumDirawat`. Menangani error NIK kembar (kode MySQL `1062`) dan pasien yang masih memiliki relasi riwayat rawat inap (kode MySQL `1451`). |

### C. Package `interfaces` (2 File)
| File | Fungsi Utama |
|---|---|
| `src/interfaces/CrudOperation.java` | Kontrak generic `CrudOperation<T>` berisi method `tambah(T)`, `ubah(T)`, `hapus(int)`, dan `getAll()`. |
| `src/interfaces/Searchable.java` | Kontrak generic `Searchable<T>` berisi method `cari(String keyword)`. |

### D. Package `model` (3 File)
| File | Fungsi Utama |
|---|---|
| `src/model/Orang.java` | `abstract class` induk untuk entitas manusia di sistem (`id`, `nama`, `noHp`) dengan abstract method `getPeran()`. |
| `src/model/Pasien.java` | Turunan (`extends Orang`) yang menambahkan atribut `nik`, `alamat`, `jenisKelamin` (`"L"`/`"P"`), dan `tanggalLahir` (`LocalDate`), serta meng-override `getPeran()` menjadi `"Pasien"`. |
| `src/model/Ringkasan.java` | Objek data *immutable* (`final` fields) penyimpan angka-angka statistik untuk ditampilkan pada 6 kartu di halaman Beranda. |

### E. Package `thread` (1 File)
| File | Fungsi Utama |
|---|---|
| `src/thread/JamThread.java` | Class `Runnable` (berjalan sebagai *daemon thread* `"jam-dashboard"`) untuk memperbarui teks `JLabel` setiap 1 detik dengan waktu real-time berformat Bahasa Indonesia. |

### F. Package `util` (2 File)
| File | Fungsi Utama |
|---|---|
| `src/util/Database.java` | Menyediakan `Database.getConnection()` ke `jdbc:mysql://localhost:3306/rs_rawat_inap` (`USER = "root"`, `PASSWORD = ""`) serta method generic `dalamTransaksi(...)` untuk menjalankan query dengan `commit`/`rollback` otomatis. |
| `src/util/Tampilan.java` | Fungsi bantu tampilan GUI: popup `info`, `peringatan`, `error` (*overloading* untuk `String` dan `Throwable`), dialog `konfirmasi`, format mata uang `rupiah(...)`, format `tanggal(...)`, dan komponen `spinnerTanggal(...)`. |

### G. Package `view` (3 File)
| File | Fungsi Utama |
|---|---|
| `src/view/Dashboard.java` | `JFrame` utama (`1000x650`) dengan header biru, panel navigasi kiri (*Beranda*, *Data Pasien*, *Keluar*), halaman Beranda berisi 6 kartu ringkasan + tombol *Refresh Data*, dan area konten dinamis `panelUtama`. |
| `src/view/DataPasien.java` | `JPanel` pengelolaan pasien yang memuat kolom pencarian Nama/NIK, tombol *Cari*, *Refresh*, *Tambah Pasien*, *Ubah*, *Hapus*, serta `JTable` daftar pasien. |
| `src/view/FormPasien.java` | `JDialog` modal untuk menambah atau mengubah pasien, lengkap dengan validasi wajib isi nama, NIK harus 16 digit angka, No. HP 8–15 digit, dan format tanggal lahir `yyyy-MM-dd` yang tidak boleh di masa depan. |

---

## 5. Status Kelengkapan File Berdasarkan Target Kelompok

Berdasarkan rancangan di `README.md`, target akhir proyek setelah seluruh bagian anggota kelompok digabungkan adalah **40 file `.java`**:

| Package | Sudah Ada | Target Akhir | File yang Belum Tersedia (Bagian Anggota Lain) |
|---|---:|---:|---|
| `app` | 1 | 1 | *(Lengkap)* |
| `interfaces` | 2 | 2 | *(Lengkap)* |
| `util` | 2 | 2 | *(Lengkap)* |
| `controller` | 2 | 6 | `RawatInapController.java`, `RuanganController.java`, `DokterController.java`, `ObatController.java` |
| `model` | 3 | 13 | `Dokter.java`, `Obat.java`, `Ruangan.java`, `RuanganFactory.java`, `RuanganVIP.java`, `RuanganKelas1.java`, `RuanganKelas2.java`, `RuanganKelas3.java`, `RiwayatRawatInap.java`, `HasilPemulangan.java` |
| `thread` | 1 | 2 | `ProsesBackground.java` |
| `view` | 3 | 14 | `DataRawatInap.java`, `FormRawatInap.java`, `RiwayatPasien.java`, `PemulanganPasien.java`, `DataRuangan.java`, `FormRuangan.java`, `DataDokter.java`, `FormDokter.java`, `DataObat.java`, `FormObat.java`, `FormDialog.java` |
| **Total** | **14** | **40** | **26 file `.java` belum digabungkan** |

---

## 6. Struktur Database (`rs_rawat_inap.sql`)

File `rs_rawat_inap.sql` membuat database **`rs_rawat_inap`** yang terdiri dari **5 tabel**:

1. **`pasien`** — Menyimpan identitas pasien (`id`, `nama`, `nik` UNIQUE, `no_hp`, `alamat`, `jenis_kelamin`, `tanggal_lahir`, `created_at`).
2. **`ruangan`** — Menyimpan daftar kamar (`id`, `nomor_ruangan` UNIQUE, `jenis`, `tarif_per_hari`, `status` [`Kosong`/`Terisi`/`Perbaikan`], `keterangan`). Sudah terisi 4 data awal (`VIP-01`, `K1-01`, `K2-01`, `K3-01`).
3. **`dokter`** — Menyimpan data dokter (`id`, `nama`, `spesialisasi`, `no_hp`, `alamat`, `created_at`).
4. **`obat`** — Menyimpan data & stok obat (`id`, `nama_obat`, `jenis_obat`, `stok >= 0`, `satuan`, `harga`, `tanggal_kedaluwarsa`).
5. **`riwayat_rawat_inap`** — Tabel transaksi rawat inap yang berelasi (*Foreign Key*) ke `pasien(id)`, `ruangan(id)`, dan `dokter(id)`, mencatat `tanggal_masuk`, `tanggal_keluar`, `diagnosis`, `status` (`Dirawat`/`Pulang`), `jenis_ruangan_snapshot`, dan `tarif_per_hari`.

---

## 7. Penerapan Konsep PBO di Kode Saat Ini

- **Encapsulation**: Seluruh atribut pada `Orang`, `Pasien`, dan `Ringkasan` menggunakan modifier `private` dan diakses melalui *getter*/*setter*.
- **Abstraction**: Penggunaan `abstract class Orang` (dengan abstract method `getPeran()`) serta interface `CrudOperation<T>` dan `Searchable<T>`.
- **Inheritance**: `Pasien extends Orang` mewarisi atribut `id`, `nama`, dan `noHp` dari `Orang`.
- **Polymorphism**:
  - *Method Overriding*: `Pasien.getPeran()` mengimplementasikan method abstrak dari `Orang`, serta `Orang.toString()`.
  - *Method Overloading*: `Tampilan.error(Component, String)` dan `Tampilan.error(Component, Throwable)`.
- **Multi-threading**: `JamThread` mengimplementasikan `Runnable` untuk menjalankan pembaruan waktu secara *asynchronous* di *background daemon thread*.

---

## 8. Cara Menjalankan Proyek

### Persiapan Awal
1. Nyalakan MySQL (misalnya melalui XAMPP / Laragon).
2. Import file `rs_rawat_inap.sql` ke MySQL / phpMyAdmin.
3. Pastikan konfigurasi `USER` dan `PASSWORD` di `src/util/Database.java` sesuai dengan MySQL lokal.
4. Pastikan file `mysql-connector-j-*.jar` ada di dalam folder `AdministrasiRS/lib/`.

### Menjalankan via Terminal CMD (dari folder `AdministrasiRS`)
```bat
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -cp "lib/*;src" src\app\Main.java
java -cp "bin;lib/*" app.Main
```

### Menjalankan via VS Code
1. Buka folder **`AdministrasiRS`** secara langsung melalui menu **File > Open Folder**.
2. Buka `src/app/Main.java`.
3. Klik tombol **`Run`** di atas `public static void main(String[] args)` atau pilih **Run Java** pada tombol ▶ di kanan atas (gunakan *Extension Pack for Java*, bukan *Run Code*).
