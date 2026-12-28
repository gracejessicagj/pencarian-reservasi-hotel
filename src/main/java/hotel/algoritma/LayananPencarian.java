package hotel.algoritma;

import hotel.data.Reservasi;

// Pemanggil strategi (context pada Strategy Pattern). Kelas ini tidak tahu algoritma mana
// yang sedang dipakai; ia hanya memanggil SearchStrategy.
public final class LayananPencarian {

    // Hasil satu pencarian untuk ditampilkan ke pengguna:
    // - cocok: reservasi dari negara yang dicari
    // - langkah: banyak data yang dibandingkan saat mencari
    // - waktuNano: waktu satu pencarian (nanodetik)
    // - mengurutkan: true bila data baru diurutkan untuk pencarian ini
    // - langkahUrut: banyak perbandingan saat mengurutkan
    // - waktuUrutNano: lama pengurutan (nanodetik)
    public record Laporan(Reservasi[] cocok, long langkah, double waktuNano,
                          boolean mengurutkan, long langkahUrut, long waktuUrutNano) {
    }

    private SearchStrategy strategi;
    private Reservasi[] data = new Reservasi[0];
    // Salinan data yang terurut; null sampai ada strategi yang membutuhkannya.
    private Reservasi[] terurut;

    public LayananPencarian(SearchStrategy strategi) {
        this.strategi = strategi;
    }

    public void setStrategi(SearchStrategy strategi) {
        this.strategi = strategi;
    }

    public void setData(Reservasi[] data) {
        this.data = data;
        this.terurut = null;
    }

    public Laporan cari(String negara) {
        boolean mengurutkan = strategi.perluTerurut() && terurut == null;
        long langkahUrut = 0;
        long waktuUrut = 0;
        if (mengurutkan) {
            long mulai = System.nanoTime();
            PengurutNegara.HasilUrut urut = PengurutNegara.urutkan(data);
            waktuUrut = System.nanoTime() - mulai;
            terurut = urut.data();
            langkahUrut = urut.perbandingan();
        }
        Reservasi[] sumber = strategi.perluTerurut() ? terurut : data;

        HasilPencarian hasil = strategi.cariSemua(sumber, negara);
        double waktu = PengukurWaktu.cariSemua(strategi, sumber, negara);

        Reservasi[] cocok = new Reservasi[hasil.indeks().length];
        for (int i = 0; i < cocok.length; i++) {
            cocok[i] = sumber[hasil.indeks()[i]];
        }
        return new Laporan(cocok, hasil.langkah(), waktu, mengurutkan, langkahUrut, waktuUrut);
    }
}
