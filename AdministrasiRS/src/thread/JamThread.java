package thread;

import java.time.LocalDateTime;           // ngambil data tanggal & jam lokal
import java.time.format.DateTimeFormatter; // ngatur format tampilan tanggal & jam jadi teks (String)
import java.util.Locale;                  // nentuin bahasa/wilayah (mis. nama hari & bulan Indonesia)
import javax.swing.JLabel;                // komponen penampil teks (di sini buat nampilin jam/tanggal)
import javax.swing.SwingUtilities;        // bantu jalankan update GUI di thread khusus Swing (EDT)

// Thread yang jalan bebas tanpa thread penjalan utama
public class JamThread implements Runnable { // Runnable: interface yang bisa dijalankan di thread
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy  |  HH:mm:ss", Locale.forLanguageTag("id-ID"));

    private final JLabel label;
    private volatile boolean berjalan = true;

    public JamThread(JLabel label) {
        this.label = label;
    }

    @Override
    public void run() {
        while (berjalan) {
            final String teks = LocalDateTime.now().format(FORMAT);
            SwingUtilities.invokeLater(() -> label.setText(teks));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
    // Membuat dan menjalankan thread sebagai daemon agar tidak menahan aplikasi saat ditutup
    public static JamThread mulai(JLabel label) {
        JamThread jam = new JamThread(label);
        Thread t = new Thread(jam, "jam-dashboard"); // bungkus thread di runnable agar bisa dijalankan di thread baru
        t.setDaemon(true);
        t.start();
        return jam;
    }
}
