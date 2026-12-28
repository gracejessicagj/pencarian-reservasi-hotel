package hotel;

import hotel.algoritma.BinarySearch;
import hotel.algoritma.LinearSearch;
import hotel.algoritma.SearchStrategy;
import hotel.data.PembacaCsv;
import hotel.data.Reservasi;
import hotel.pengujian.Pengujian;
import hotel.tampilan.JendelaUtama;
import hotel.tampilan.PenyimpanHasil;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Titik masuk program.
//   (tanpa argumen)   membuka aplikasi
//   --uji FOLDER      menjalankan pengujian lalu menyimpan CSV dan grafik ke FOLDER
public final class AplikasiUtama {

    // Algoritma yang bisa dipilih pengguna. Algoritma baru cukup didaftarkan di sini.
    private static final SearchStrategy[] STRATEGI = {new LinearSearch(), new BinarySearch()};

    private AplikasiUtama() {
    }

    public static void main(String[] args) throws Exception {
        Path folder = folderAplikasi();
        Path csv = folder.resolve("data").resolve("hotel_bookings.csv");
        if (args.length == 2 && args[0].equals("--uji")) {
            jalankanUji(PembacaCsv.baca(csv).data(), Path.of(args[1]));
            return;
        }
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        SwingUtilities.invokeLater(() -> bukaJendela(csv, folder.resolve("hasil")));
    }

    // Folder yang berisi data/hotel_bookings.csv: folder kerja, atau salah satu folder di atasnya.
    private static Path folderAplikasi() {
        Path kerja = Path.of("").toAbsolutePath();
        for (Path folder = kerja; folder != null; folder = folder.getParent()) {
            if (Files.exists(folder.resolve("data").resolve("hotel_bookings.csv"))) {
                return folder;
            }
        }
        return kerja;
    }

    private static void bukaJendela(Path csv, Path folderHasil) {
        try {
            JendelaUtama.buat(PembacaCsv.baca(csv), STRATEGI, folderHasil).setVisible(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Dataset tidak dapat dibaca.\nPastikan berkas ini ada dan tidak rusak:\n" + csv
                            + "\n\nRincian: " + e, "Dataset tidak dapat dibaca", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static void jalankanUji(Reservasi[] dataset, Path folder) throws IOException {
        Pengujian.Baris[] hasil = Pengujian.jalankan(dataset, persen -> System.out.println("Pengujian " + persen + "%"));
        PenyimpanHasil.simpan(folder, hasil, Pengujian.jalankanDataPenuh(dataset));
        System.out.println("Hasil disimpan di " + folder.toAbsolutePath());
    }
}
