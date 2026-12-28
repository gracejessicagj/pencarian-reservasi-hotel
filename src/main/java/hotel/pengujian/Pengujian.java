package hotel.pengujian;

import hotel.algoritma.BinarySearch;
import hotel.algoritma.HasilPencarian;
import hotel.algoritma.LinearSearch;
import hotel.algoritma.PengukurWaktu;
import hotel.algoritma.PengurutNegara;
import hotel.algoritma.SearchStrategy;
import hotel.data.PengambilSampel;
import hotel.data.Reservasi;
import java.util.function.IntConsumer;
import java.util.function.ToDoubleFunction;

// Menguji kedua algoritma pada n = 100 s.d. 1000 dengan tiga skenario:
//
// - best   : target ada di posisi yang pertama kali diperiksa
//            (Linear -> indeks 0, Binary -> indeks tengah);
// - average: setiap negara yang ada di sampel dicari satu kali, lalu dirata-rata;
// - worst  : target "ZZZ", yang tidak ada di dataset.
//
// Yang diuji adalah cariSatu, karena cariSemua milik Linear Search selalu memeriksa
// seluruh data sehingga tidak punya best case.
//
// Langkahnya: (1) ambil 31 sampel untuk tiap ukuran data, (2) hitung langkah tiap sampel,
// (3) ukur waktu tiap sampel dalam 5 putaran dan ambil yang tercepat, (4) laporkan rata-rata
// langkah dan median waktu dari 31 sampel itu.
public final class Pengujian {

    public static final int[] UKURAN = {100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};
    public static final int BANYAK_SAMPEL = 31;
    // Titik awal pengacakan. Nilai yang sama selalu menghasilkan sampel yang sama.
    public static final long SEED = 2026;
    public static final String TIDAK_ADA = "ZZZ";

    private static final int PUTARAN_UKUR = 5;
    private static final int SAMPEL_PEMANASAN = 12;
    private static final int SKENARIO = 3;
    private static final SearchStrategy LINEAR = new LinearSearch();
    private static final SearchStrategy BINARY = new BinarySearch();

    // Rata-rata langkah dan median waktu untuk satu skenario.
    public record Ukur(double langkah, double nano) {
    }

    // Hasil satu ukuran data. Indeks 0 = best, 1 = average, 2 = worst.
    public record Baris(int n, double negaraUnik, Ukur[] linear, Ukur[] binary,
                        double teoriRataLinear, double langkahUrut, double nanoUrut) {
    }

    // Hasil cariSemua untuk satu negara pada seluruh data.
    public record BarisPenuh(String negara, int cocok, long langkahLinear, long langkahBinary,
                             double nanoLinear, double nanoBinary) {
    }

    // Hasil cariSemua pada seluruh data beserta biaya pengurutannya.
    public record HasilPenuh(int n, BarisPenuh[] baris, long langkahUrut, double nanoUrut) {
    }

    // Satu sampel acak: datanya, target tiap skenario, dan waktu tercepat yang tercatat.
    private static final class Sampel {
        final Reservasi[] acak;
        final Reservasi[] terurut;
        final long langkahUrut;
        final String[] negara;
        final String[][] targetLinear;
        final String[][] targetBinary;
        final double[] waktuLinear = new double[SKENARIO];
        final double[] waktuBinary = new double[SKENARIO];
        double waktuUrut;

        Sampel(Reservasi[] dataset, int n, long seed) {
            acak = PengambilSampel.ambil(dataset, n, seed);
            PengurutNegara.HasilUrut urut = PengurutNegara.urutkan(acak);
            terurut = urut.data();
            langkahUrut = urut.perbandingan();
            negara = PengurutNegara.negaraUnik(terurut);
            for (int i = 0; i < negara.length; i++) {
                negara[i] = salin(negara[i]);
            }
            targetLinear = new String[][] {{salin(acak[0].negara())}, negara, {TIDAK_ADA}};
            targetBinary = new String[][] {{salin(terurut[(n - 1) / 2].negara())}, negara, {TIDAK_ADA}};
        }

        // Gangguan dari program lain hanya bisa memperlambat, jadi yang disimpan waktu tercepat.
        void ukurWaktu(boolean putaranPertama) {
            for (int k = 0; k < SKENARIO; k++) {
                double linear = PengukurWaktu.cariSatu(LINEAR, acak, targetLinear[k]);
                double binary = PengukurWaktu.cariSatu(BINARY, terurut, targetBinary[k]);
                waktuLinear[k] = putaranPertama ? linear : Math.min(waktuLinear[k], linear);
                waktuBinary[k] = putaranPertama ? binary : Math.min(waktuBinary[k], binary);
            }
            double urut = PengukurWaktu.urutkan(acak);
            waktuUrut = putaranPertama ? urut : Math.min(waktuUrut, urut);
        }
    }

    private Pengujian() {
    }

    // Menjalankan seluruh pengujian. kemajuan menerima persentase 1 s.d. 100.
    public static Baris[] jalankan(Reservasi[] dataset, IntConsumer kemajuan) {
        Sampel[][] sampel = new Sampel[UKURAN.length][BANYAK_SAMPEL];
        for (int i = 0; i < UKURAN.length; i++) {
            for (int s = 0; s < BANYAK_SAMPEL; s++) {
                sampel[i][s] = new Sampel(dataset, UKURAN[i], SEED + 1000L * UKURAN[i] + s);
            }
        }
        // Pemanasan: Java baru mengompilasi kode menjadi cepat setelah dijalankan berkali-kali.
        for (int s = 0; s < SAMPEL_PEMANASAN; s++) {
            for (Sampel[] satuUkuran : sampel) {
                satuUkuran[s].ukurWaktu(true);
            }
        }
        int selesai = 0;
        for (int putaran = 0; putaran < PUTARAN_UKUR; putaran++) {
            for (int s = 0; s < BANYAK_SAMPEL; s++) {
                for (Sampel[] satuUkuran : sampel) {
                    satuUkuran[s].ukurWaktu(putaran == 0);
                }
                selesai++;
                kemajuan.accept(selesai * 100 / (PUTARAN_UKUR * BANYAK_SAMPEL));
            }
        }
        Baris[] hasil = new Baris[UKURAN.length];
        for (int i = 0; i < UKURAN.length; i++) {
            hasil[i] = ringkas(UKURAN[i], sampel[i]);
        }
        return hasil;
    }

    private static Baris ringkas(int n, Sampel[] sampel) {
        Ukur[] linear = new Ukur[SKENARIO];
        Ukur[] binary = new Ukur[SKENARIO];
        for (int k = 0; k < SKENARIO; k++) {
            int skenario = k;
            linear[k] = new Ukur(rata(sampel, x -> rataLangkah(LINEAR, x.acak, x.targetLinear[skenario])),
                    median(sampel, x -> x.waktuLinear[skenario]));
            binary[k] = new Ukur(rata(sampel, x -> rataLangkah(BINARY, x.terurut, x.targetBinary[skenario])),
                    median(sampel, x -> x.waktuBinary[skenario]));
        }
        return new Baris(n, rata(sampel, x -> x.negara.length), linear, binary,
                rata(sampel, x -> teoriRataLinear(x.terurut)),
                rata(sampel, x -> x.langkahUrut), median(sampel, x -> x.waktuUrut));
    }

    // Fitur aplikasi (cariSemua) pada seluruh data: hasil banyak, sedang, sedikit, dan tidak ada.
    public static HasilPenuh jalankanDataPenuh(Reservasi[] dataset) {
        PengurutNegara.HasilUrut urut = PengurutNegara.urutkan(dataset);
        double waktuUrut = Double.MAX_VALUE;
        for (int i = 0; i < 15; i++) {
            waktuUrut = Math.min(waktuUrut, PengukurWaktu.urutkan(dataset));
        }
        String[] negara = {"PRT", "GBR", "IDN", TIDAK_ADA};
        BarisPenuh[] baris = new BarisPenuh[negara.length];
        for (int i = 0; i < negara.length; i++) {
            HasilPencarian linear = LINEAR.cariSemua(dataset, negara[i]);
            HasilPencarian binary = BINARY.cariSemua(urut.data(), negara[i]);
            baris[i] = new BarisPenuh(negara[i], linear.indeks().length, linear.langkah(), binary.langkah(),
                    PengukurWaktu.cariSemua(LINEAR, dataset, negara[i]),
                    PengukurWaktu.cariSemua(BINARY, urut.data(), negara[i]));
        }
        return new HasilPenuh(dataset.length, baris, urut.perbandingan(), waktuUrut);
    }

    private static double rataLangkah(SearchStrategy strategi, Reservasi[] data, String[] target) {
        long jumlah = 0;
        for (String negara : target) {
            jumlah += strategi.cariSatu(data, negara).langkah();
        }
        return (double) jumlah / target.length;
    }

    // Harapan posisi kemunculan pertama negara yang punya m baris pada n data acak adalah
    // (n + 1) / (m + 1). Nilai ini dirata-rata untuk semua negara di sampel.
    private static double teoriRataLinear(Reservasi[] terurut) {
        double jumlah = 0;
        int banyakNegara = 0;
        int m = 0;
        for (int i = 0; i < terurut.length; i++) {
            m++;
            boolean akhirKelompok = i == terurut.length - 1
                    || !terurut[i].negara().equals(terurut[i + 1].negara());
            if (akhirKelompok) {
                jumlah += (terurut.length + 1.0) / (m + 1.0);
                banyakNegara++;
                m = 0;
            }
        }
        return jumlah / banyakNegara;
    }

    private static double rata(Sampel[] sampel, ToDoubleFunction<Sampel> nilai) {
        double jumlah = 0;
        for (Sampel s : sampel) {
            jumlah += nilai.applyAsDouble(s);
        }
        return jumlah / sampel.length;
    }

    // Nilai tengah setelah diurutkan (banyak sampel selalu ganjil).
    private static double median(Sampel[] sampel, ToDoubleFunction<Sampel> nilai) {
        double[] a = new double[sampel.length];
        for (int i = 0; i < a.length; i++) {
            double v = nilai.applyAsDouble(sampel[i]);
            int j = i - 1;
            while (j >= 0 && a[j] > v) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = v;
        }
        return a[a.length / 2];
    }

    // Objek String baru, agar equals tidak selesai lebih cepat hanya karena objeknya sama.
    private static String salin(String teks) {
        return new String(teks.toCharArray());
    }
}
