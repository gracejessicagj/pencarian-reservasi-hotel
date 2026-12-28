package hotel.tampilan;

import hotel.pengujian.Pengujian;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

// Menyimpan hasil pengujian ke sebuah folder: dua tabel CSV dan dua grafik PNG.
public final class PenyimpanHasil {

    private PenyimpanHasil() {
    }

    public static void simpan(Path folder, Pengujian.Baris[] hasil, Pengujian.HasilPenuh penuh) throws IOException {
        Files.createDirectories(folder);
        simpanCsv(folder.resolve("hasil_uji.csv"), hasil);
        simpanCsvPenuh(folder.resolve("hasil_data_penuh.csv"), penuh);
        PanelGrafik.simpanPng(hasil, true, folder.resolve("grafik_waktu.png"));
        PanelGrafik.simpanPng(hasil, false, folder.resolve("grafik_langkah.png"));
    }

    private static void simpanCsv(Path berkas, Pengujian.Baris[] hasil) throws IOException {
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(berkas, StandardCharsets.UTF_8))) {
            w.println("n,negara_unik,"
                    + "linear_best_langkah,linear_avg_langkah,linear_worst_langkah,"
                    + "binary_best_langkah,binary_avg_langkah,binary_worst_langkah,"
                    + "linear_best_ns,linear_avg_ns,linear_worst_ns,"
                    + "binary_best_ns,binary_avg_ns,binary_worst_ns,"
                    + "teori_linear_avg,urut_langkah,urut_ns");
            for (Pengujian.Baris b : hasil) {
                StringBuilder s = new StringBuilder();
                s.append(b.n()).append(',').append(angka(b.negaraUnik()));
                for (Pengujian.Ukur u : b.linear()) {
                    s.append(',').append(angka(u.langkah()));
                }
                for (Pengujian.Ukur u : b.binary()) {
                    s.append(',').append(angka(u.langkah()));
                }
                for (Pengujian.Ukur u : b.linear()) {
                    s.append(',').append(angka(u.nano()));
                }
                for (Pengujian.Ukur u : b.binary()) {
                    s.append(',').append(angka(u.nano()));
                }
                s.append(',').append(angka(b.teoriRataLinear()));
                s.append(',').append(angka(b.langkahUrut()));
                s.append(',').append(angka(b.nanoUrut()));
                w.println(s);
            }
        }
    }

    private static void simpanCsvPenuh(Path berkas, Pengujian.HasilPenuh penuh) throws IOException {
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(berkas, StandardCharsets.UTF_8))) {
            w.println("n,negara,jumlah_cocok,linear_langkah,binary_langkah,linear_ns,binary_ns,urut_langkah,urut_ns");
            for (Pengujian.BarisPenuh b : penuh.baris()) {
                w.println(penuh.n() + "," + b.negara() + "," + b.cocok() + ","
                        + b.langkahLinear() + "," + b.langkahBinary() + ","
                        + angka(b.nanoLinear()) + "," + angka(b.nanoBinary()) + ","
                        + penuh.langkahUrut() + "," + angka(penuh.nanoUrut()));
            }
        }
    }

    // Titik sebagai tanda desimal, supaya CSV terbaca sama di semua program.
    private static String angka(double nilai) {
        return String.format(Locale.ROOT, "%.4f", nilai);
    }
}
