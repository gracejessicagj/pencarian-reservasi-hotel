package hotel.algoritma;

import hotel.data.Reservasi;

// Merge Sort buatan sendiri untuk menyiapkan data Binary Search. O(n log n), stabil.
public final class PengurutNegara {

    // Salinan data yang sudah terurut beserta jumlah perbandingannya.
    public record HasilUrut(Reservasi[] data, long perbandingan) {
    }

    private PengurutNegara() {
    }

    public static HasilUrut urutkan(Reservasi[] asal) {
        Reservasi[] data = asal.clone();
        long perbandingan = bagi(data, new Reservasi[data.length], 0, data.length);
        return new HasilUrut(data, perbandingan);
    }

    // Mengurutkan data[kiri..kanan) dan mengembalikan jumlah perbandingan.
    private static long bagi(Reservasi[] data, Reservasi[] bantu, int kiri, int kanan) {
        if (kanan - kiri < 2) {
            return 0;
        }
        int tengah = kiri + (kanan - kiri) / 2;
        long jumlah = bagi(data, bantu, kiri, tengah) + bagi(data, bantu, tengah, kanan);
        return jumlah + gabung(data, bantu, kiri, tengah, kanan);
    }

    private static long gabung(Reservasi[] data, Reservasi[] bantu, int kiri, int tengah, int kanan) {
        long jumlah = 0;
        int i = kiri;
        int j = tengah;
        int k = kiri;
        while (i < tengah && j < kanan) {
            jumlah++;
            if (data[i].negara().compareTo(data[j].negara()) <= 0) {
                bantu[k++] = data[i++];
            } else {
                bantu[k++] = data[j++];
            }
        }
        while (i < tengah) {
            bantu[k++] = data[i++];
        }
        while (j < kanan) {
            bantu[k++] = data[j++];
        }
        for (int x = kiri; x < kanan; x++) {
            data[x] = bantu[x];
        }
        return jumlah;
    }

    // Daftar kode negara unik dari data yang sudah terurut.
    public static String[] negaraUnik(Reservasi[] terurut) {
        int jumlah = 0;
        for (int i = 0; i < terurut.length; i++) {
            if (i == 0 || !terurut[i].negara().equals(terurut[i - 1].negara())) {
                jumlah++;
            }
        }
        String[] unik = new String[jumlah];
        int k = 0;
        for (int i = 0; i < terurut.length; i++) {
            if (i == 0 || !terurut[i].negara().equals(terurut[i - 1].negara())) {
                unik[k++] = terurut[i].negara();
            }
        }
        return unik;
    }
}
