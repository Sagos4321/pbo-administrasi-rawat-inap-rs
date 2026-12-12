package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.RiwayatRawatInap;
import thread.RiwayatBackgroundTask;
import util.Tampilan;

public class RiwayatPasienView extends JPanel {

    private final JTextField txtCari = new JTextField(20);
    private final JButton btnMuat = new JButton("Muat Riwayat");
    private final JLabel lblStatus = new JLabel("Siap");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "ID", "Pasien", "Ruangan", "Dokter",
                "Tgl Masuk", "Tgl Keluar", "Diagnosis", "Status", "Tarif/Hari"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    public RiwayatPasienView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblJudul = new JLabel("RIWAYAT RAWAT INAP PASIEN");
        lblJudul.setFont(lblJudul.getFont().deriveFont(20f));
        add(lblJudul, BorderLayout.NORTH);

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAtas.add(new JLabel("Cari Pasien / NIK / Ruangan:"));
        panelAtas.add(txtCari);
        panelAtas.add(btnMuat);
        panelAtas.add(lblStatus);

        add(panelAtas, BorderLayout.PAGE_START);

        tabel.setRowHeight(25);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(160);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(110);
        tabel.getColumnModel().getColumn(6).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(7).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(8).setPreferredWidth(120);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnMuat.addActionListener(e -> ambilRiwayat());
        ambilRiwayat();
    }

    public void ambilRiwayat() {
        btnMuat.setEnabled(false);
        lblStatus.setText("Mengambil riwayat di background...");

        RiwayatBackgroundTask.muatRiwayat(
            txtCari.getText().trim(),
            daftar -> {
                model.setRowCount(0);
                for (RiwayatRawatInap r : daftar) {
                    model.addRow(new Object[]{
                        r.getId(),
                        r.getNamaPasien(),
                        r.getNomorRuangan(),
                        r.getNamaDokter() != null ? r.getNamaDokter() : "-",
                        Tampilan.tanggal(r.getTanggalMasuk()),
                        Tampilan.tanggal(r.getTanggalKeluar()),
                        r.getDiagnosis(),
                        r.getStatus(),
                        r.getTarifPerHari() != null ? Tampilan.rupiah(r.getTarifPerHari().doubleValue()) : Tampilan.rupiah(0)
                    });
                }
                btnMuat.setEnabled(true);
                lblStatus.setText("Selesai (" + daftar.size() + " data)");
            },
            err -> {
                btnMuat.setEnabled(true);
                lblStatus.setText("Gagal memuat");
                Tampilan.error(this, "Gagal mengambil riwayat pasien:\n" + err.getMessage());
            }
        );
    }
}