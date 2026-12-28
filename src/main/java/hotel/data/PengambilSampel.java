package hotel.data;

import java.util.Random;

// Mengambil sampel acak tanpa pengembalian dari dataset asli (Fisher-Yates sebagian).
public final class PengambilSampel {

    private PengambilSampel() {
    }

    // Seed yang sama selalu menghasilkan sampel yang sama.
    public static Reservasi[] ambil(Reservasi[] sumber, int n, long seed) {
        if (n < 1 || n > sumber.length) {
            throw new IllegalArgumentException("n harus 1 sampai " + sumber.length);
        }
        Reservasi[] kolam = sumber.clone();
        Random acak = new Random(seed);
        Reservasi[] sampel = new Reservasi[n];
        for (int i = 0; i < n; i++) {
            int j = i + acak.nextInt(kolam.length - i);
            Reservasi terpilih = kolam[j];
            kolam[j] = kolam[i];
            kolam[i] = terpilih;
            sampel[i] = terpilih;
        }
        return sampel;
    }
}
