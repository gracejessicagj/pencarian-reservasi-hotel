package hotel.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Membaca hotel_bookings.csv dan membersihkan kolom country:
// 1. baris dengan country "NULL" dibuang karena tidak dapat dicari;
// 2. kode "CN" disatukan ke "CHN" karena keduanya berarti Tiongkok.
public final class PembacaCsv {

    // Data bersih beserta catatan pembersihannya.
    public record Dataset(Reservasi[] data, int totalBaris, int negaraKosong, int kodeCnDiubah) {
    }

    private PembacaCsv() {
    }

    public static Dataset baca(Path berkas) throws IOException {
        List<Reservasi> hasil = new ArrayList<>(120_000);
        int nomor = 0;
        int kosong = 0;
        int cn = 0;
        try (BufferedReader pembaca = Files.newBufferedReader(berkas, StandardCharsets.UTF_8)) {
            String judul = pembaca.readLine();
            if (judul == null) {
                throw new IOException("Berkas CSV kosong: " + berkas);
            }
            String[] kolom = judul.split(",", -1);
            int kHotel = posisi(kolom, "hotel");
            int kNegara = posisi(kolom, "country");
            int kTahun = posisi(kolom, "arrival_date_year");
            int kBulan = posisi(kolom, "arrival_date_month");
            int kTanggal = posisi(kolom, "arrival_date_day_of_month");

            String baris;
            while ((baris = pembaca.readLine()) != null) {
                if (baris.isBlank()) {
                    continue;
                }
                nomor++;
                // Dataset ini tidak memakai tanda kutip, jadi pemisahan dengan koma aman.
                String[] sel = baris.split(",", -1);
                if (sel.length != kolom.length) {
                    throw new IOException("Jumlah kolom tidak sesuai pada baris data ke-" + nomor);
                }
                String negara = sel[kNegara].trim();
                if (negara.isEmpty() || negara.equals("NULL")) {
                    kosong++;
                    continue;
                }
                if (negara.equals("CN")) {
                    negara = "CHN";
                    cn++;
                }
                try {
                    hasil.add(new Reservasi(nomor, sel[kHotel], negara,
                            Integer.parseInt(sel[kTahun]), sel[kBulan], Integer.parseInt(sel[kTanggal])));
                } catch (NumberFormatException e) {
                    throw new IOException("Tahun atau tanggal bukan angka pada baris data ke-" + nomor, e);
                }
            }
        }
        return new Dataset(hasil.toArray(new Reservasi[0]), nomor, kosong, cn);
    }

    private static int posisi(String[] kolom, String nama) throws IOException {
        for (int i = 0; i < kolom.length; i++) {
            if (kolom[i].equals(nama)) {
                return i;
            }
        }
        throw new IOException("Kolom '" + nama + "' tidak ada di CSV");
    }
}
