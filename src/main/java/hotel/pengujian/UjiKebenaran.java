package hotel.pengujian;

import hotel.algoritma.BinarySearch;
import hotel.algoritma.HasilPencarian;
import hotel.algoritma.LayananPencarian;
import hotel.algoritma.LinearSearch;
import hotel.algoritma.PengurutNegara;
import hotel.algoritma.SearchStrategy;
import hotel.data.NamaNegara;
import hotel.data.PembacaCsv;
import hotel.data.PengambilSampel;
import hotel.data.Reservasi;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

// Uji kebenaran tanpa library tambahan. Program berhenti dengan error bila ada yang salah.
public final class UjiKebenaran {

    private static final SearchStrategy LINEAR = new LinearSearch();
    private static final SearchStrategy BINARY = new BinarySearch();
    private static int lulus = 0;

    private UjiKebenaran() {
    }

    public static void main(String[] args) throws Exception {
        PembacaCsv.Dataset d = PembacaCsv.baca(Path.of(args.length > 0 ? args[0] : "data/hotel_bookings.csv"));
        Reservasi[] terurut = PengurutNegara.urutkan(d.data()).data();
        String[] negara = PengurutNegara.negaraUnik(terurut);
        System.out.println("Baris CSV: " + d.totalBaris() + ", country kosong: " + d.negaraKosong()
                + ", CN menjadi CHN: " + d.kodeCnDiubah() + ", siap dipakai: " + d.data().length
                + ", negara unik: " + negara.length);

        ujiDataset(d);
        ujiDataKosong();
        ujiSampel(d.data());
        ujiAlgoritma(d.data());
        for (String kode : negara) {
            bandingkan(d.data(), terurut, kode);
        }
        ujiLayanan(d.data());
        ujiNamaNegara(negara);
        System.out.println("SEMUA UJI LULUS (" + lulus + " pemeriksaan)");
    }

    private static void ujiDataset(PembacaCsv.Dataset d) {
        periksa(d.totalBaris() == 119_390, "jumlah baris dataset 119.390");
        periksa(d.data().length == d.totalBaris() - d.negaraKosong(), "baris bersih = total - kosong");
        for (Reservasi r : d.data()) {
            if (!r.negara().matches("[A-Z]{3}")) {
                throw new IllegalStateException("GAGAL: kode negara tidak wajar: " + r);
            }
        }
        lulus++;
    }

    private static void ujiDataKosong() {
        Reservasi[] kosong = new Reservasi[0];
        periksa(!LINEAR.cariSatu(kosong, "PRT").ditemukan(), "linear pada data kosong");
        periksa(!BINARY.cariSatu(kosong, "PRT").ditemukan(), "binary pada data kosong");
        periksa(!LINEAR.cariSemua(kosong, "PRT").ditemukan(), "linear semua pada data kosong");
        periksa(!BINARY.cariSemua(kosong, "PRT").ditemukan(), "binary semua pada data kosong");
    }

    private static void ujiSampel(Reservasi[] dataset) {
        Reservasi[] a = PengambilSampel.ambil(dataset, 1000, 7);
        Reservasi[] b = PengambilSampel.ambil(dataset, 1000, 7);
        Set<Integer> nomor = new HashSet<>();
        for (int i = 0; i < a.length; i++) {
            periksa(a[i] == b[i], "seed sama menghasilkan sampel sama");
            nomor.add(a[i].nomor());
        }
        periksa(nomor.size() == 1000, "sampel tidak mengandung baris ganda");
    }

    private static void ujiAlgoritma(Reservasi[] dataset) {
        for (int n = 1; n <= 1000; n += (n < 40 ? 1 : 80)) {
            for (int seed = 0; seed < 5; seed++) {
                Reservasi[] acak = PengambilSampel.ambil(dataset, n, seed);
                Reservasi[] urut = PengurutNegara.urutkan(acak).data();
                for (int i = 1; i < n; i++) {
                    periksa(urut[i - 1].negara().compareTo(urut[i].negara()) <= 0, "data terurut");
                }
                int total = 0;
                for (String negara : PengurutNegara.negaraUnik(urut)) {
                    total += bandingkan(acak, urut, negara);
                }
                periksa(total == n, "jumlah semua kelompok negara = n");
                periksa(bandingkan(acak, urut, "ZZZ") == 0, "ZZZ tidak ada");
                periksa(bandingkan(acak, urut, "AAA") == 0, "AAA tidak ada");

                int batas = 32 - Integer.numberOfLeadingZeros(n);          // floor(log2 n) + 1
                periksa(LINEAR.cariSatu(acak, acak[0].negara()).langkah() == 1, "best linear = 1");
                periksa(LINEAR.cariSatu(acak, "ZZZ").langkah() == n, "worst linear = n");
                periksa(BINARY.cariSatu(urut, urut[(n - 1) / 2].negara()).langkah() == 1, "best binary = 1");
                periksa(BINARY.cariSatu(urut, "ZZZ").langkah() == batas, "worst binary = floor(log2 n) + 1");
            }
        }
    }

    // Kedua algoritma harus menemukan reservasi yang sama. Mengembalikan jumlahnya.
    private static int bandingkan(Reservasi[] acak, Reservasi[] urut, String negara) {
        HasilPencarian l = LINEAR.cariSemua(acak, negara);
        HasilPencarian b = BINARY.cariSemua(urut, negara);
        periksa(l.langkah() == acak.length, "linear semua memeriksa n data: " + negara);
        periksa(l.indeks().length == b.indeks().length, "jumlah hasil sama: " + negara);
        Set<Integer> nomor = new HashSet<>();
        for (int i : l.indeks()) {
            if (!acak[i].negara().equals(negara) || !nomor.add(acak[i].nomor())) {
                throw new IllegalStateException("GAGAL: hasil linear salah: " + negara);
            }
        }
        for (int i : b.indeks()) {
            if (!urut[i].negara().equals(negara) || !nomor.remove(urut[i].nomor())) {
                throw new IllegalStateException("GAGAL: hasil binary salah: " + negara);
            }
        }
        periksa(nomor.isEmpty(), "isi hasil sama: " + negara);

        boolean ada = l.indeks().length > 0;
        periksa(LINEAR.cariSatu(acak, negara).ditemukan() == ada, "linear satu: " + negara);
        HasilPencarian satu = BINARY.cariSatu(urut, negara);
        periksa(satu.ditemukan() == ada, "binary satu: " + negara);
        periksa(!ada || urut[satu.indeks()[0]].negara().equals(negara), "binary satu benar: " + negara);
        return l.indeks().length;
    }

    // Strategi ditukar pada layanan yang sama tanpa mengubah cara memanggilnya.
    private static void ujiLayanan(Reservasi[] dataset) {
        Reservasi[] data = PengambilSampel.ambil(dataset, 1000, 1);
        Reservasi[] asli = data.clone();
        LayananPencarian layanan = new LayananPencarian(LINEAR);
        layanan.setData(data);

        LayananPencarian.Laporan linear = layanan.cari("PRT");
        periksa(!linear.mengurutkan() && linear.langkahUrut() == 0, "linear tidak mengurutkan");
        layanan.setStrategi(BINARY);
        LayananPencarian.Laporan pertama = layanan.cari("PRT");
        periksa(pertama.mengurutkan() && pertama.langkahUrut() > 0, "binary pertama mengurutkan");
        LayananPencarian.Laporan kedua = layanan.cari("PRT");
        periksa(!kedua.mengurutkan(), "binary kedua tidak mengurutkan lagi");
        periksa(linear.cocok().length == pertama.cocok().length, "layanan: jumlah hasil sama");
        periksa(linear.waktuNano() > 0 && pertama.waktuNano() > 0, "layanan: waktu terukur");
        for (int i = 0; i < data.length; i++) {
            periksa(data[i] == asli[i], "data asli tidak berubah");
        }
        layanan.setData(PengambilSampel.ambil(dataset, 100, 1));
        periksa(layanan.cari("PRT").mengurutkan(), "data baru diurutkan ulang");
        periksa(layanan.cari("ZZZ").cocok().length == 0, "layanan: negara tidak ada");
    }

    private static void ujiNamaNegara(String[] negara) {
        for (String kode : negara) {
            periksa(!NamaNegara.label(kode).equals(kode), "negara punya nama: " + kode);
            periksa(kode.equals(NamaNegara.cariKode(NamaNegara.label(kode))), "label dikenali: " + kode);
            periksa(kode.equals(NamaNegara.cariKode(kode.toLowerCase())), "kode dikenali: " + kode);
        }
        periksa("IDN".equals(NamaNegara.cariKode(" Indonesia ")), "nama lengkap");
        periksa("GBR".equals(NamaNegara.cariKode("inggris")), "awal nama");
        periksa("ZZZ".equals(NamaNegara.cariKode("zzz")), "kode yang tidak ada tetap bisa dicari");
        periksa("USA".equals(NamaNegara.cariKode("amerika")), "awal nama, nama lain hanya mengandung");
        periksa(NamaNegara.cariKode("korea") == null, "awal nama yang cocok dengan dua negara");
        periksa(NamaNegara.cariKode("") == null, "kosong");
        periksa(NamaNegara.cariKode("12") == null, "angka");
        periksa(NamaNegara.cariKode("negeri dongeng") == null, "nama asal-asalan");
    }

    private static void periksa(boolean benar, String nama) {
        if (!benar) {
            throw new IllegalStateException("GAGAL: " + nama);
        }
        lulus++;
    }
}
