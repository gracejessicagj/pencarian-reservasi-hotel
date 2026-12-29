package hotel.algoritma;

import hotel.data.Reservasi;

// Mengukur waktu operasi yang sangat singkat.
//
// Satu pencarian bisa selesai dalam beberapa nanodetik, sedangkan jam sistem di Windows
// hanya teliti sampai 100 nanodetik. Karena itu pencarian diulang sampai total waktunya
// minimal 0,4 milidetik, lalu total itu dibagi banyaknya ulangan.
public final class PengukurWaktu {

    private static final long DURASI_MINIMAL = 400_000;
    private static final long DURASI_PEMANASAN = 100_000_000;
    private static final int BANYAK_UKUR = 51;

    // Operasi yang dijalankan sebanyak kali, lalu mengembalikan angka dari hasilnya.
    private interface Operasi {
        long ulangi(int kali);
    }

    // Menampung angka hasil, supaya JVM tidak membuang operasi yang hasilnya tidak dipakai.
    private static volatile long penampung;

    private PengukurWaktu() {
    }

    // Waktu satu cariSatu (nanodetik), rata-rata dari semua target.
    public static double cariSatu(SearchStrategy strategi, Reservasi[] data, String[] target) {
        double sekaliPutaran = ukur(kali -> {
            long langkah = 0;
            for (int i = 0; i < kali; i++) {
                for (String negara : target) {
                    langkah += strategi.cariSatu(data, negara).langkah();
                }
            }
            return langkah;
        });
        return sekaliPutaran / target.length;
    }

    // Waktu satu cariSemua (nanodetik), tercepat dari 51 kali pengukuran.
    public static double cariSemua(SearchStrategy strategi, Reservasi[] data, String negara) {
        Operasi operasi = kali -> {
            long jumlah = 0;
            for (int i = 0; i < kali; i++) {
                jumlah += strategi.cariSemua(data, negara).indeks().length;
            }
            return jumlah;
        };
        panaskan(operasi);
        double tercepat = Double.MAX_VALUE;
        for (int u = 0; u < BANYAK_UKUR; u++) {
            tercepat = Math.min(tercepat, ukur(operasi));
        }
        return tercepat;
    }

    // Waktu sekali mengurutkan data (nanodetik). Tidak diulang, karena sekali mengurutkan
    // sudah cukup lama untuk diukur dan di aplikasi pun data hanya diurutkan sekali.
    public static double urutkan(Reservasi[] data) {
        long mulai = System.nanoTime();
        penampung = PengurutNegara.urutkan(data).perbandingan();
        return System.nanoTime() - mulai;
    }

    // Dijalankan sesaat tanpa dicatat, supaya JVM sempat mengompilasi kodenya menjadi cepat.
    private static void panaskan(Operasi operasi) {
        long mulai = System.nanoTime();
        while (System.nanoTime() - mulai < DURASI_PEMANASAN) {
            penampung = operasi.ulangi(1);
        }
    }

    private static double ukur(Operasi operasi) {
        int kali = 1;
        while (true) {
            long mulai = System.nanoTime();
            long hasil = operasi.ulangi(kali);
            long lama = System.nanoTime() - mulai;
            penampung = hasil;
            if (lama >= DURASI_MINIMAL) {
                return (double) lama / kali;
            }
            kali *= 2;
        }
    }
}
