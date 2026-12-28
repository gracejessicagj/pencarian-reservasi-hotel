package hotel.algoritma;

import hotel.data.Reservasi;

// Binary Search rekursif. Data wajib terurut menaik berdasarkan negara.
public final class BinarySearch implements SearchStrategy {

    // Menghitung langkah selama satu pencarian.
    private static final class Penghitung {
        long langkah;
    }

    @Override
    public String nama() {
        return "Binary Search (rekursif)";
    }

    @Override
    public boolean perluTerurut() {
        return true;
    }

    // Best O(1), worst O(log n).
    @Override
    public HasilPencarian cariSatu(Reservasi[] data, String negara) {
        Penghitung p = new Penghitung();
        int indeks = cari(data, negara, 0, data.length - 1, p);
        return HasilPencarian.satu(indeks, p.langkah);
    }

    private int cari(Reservasi[] data, String negara, int kiri, int kanan, Penghitung p) {
        if (kiri > kanan) {
            return -1;                                   // basis: tidak ditemukan
        }
        int tengah = kiri + (kanan - kiri) / 2;
        p.langkah++;
        int banding = negara.compareTo(data[tengah].negara());
        if (banding == 0) {
            return tengah;                               // basis: ditemukan
        }
        if (banding < 0) {
            return cari(data, negara, kiri, tengah - 1, p);
        }
        return cari(data, negara, tengah + 1, kanan, p);
    }

    // Negara yang sama berdampingan setelah diurutkan. Cukup cari batas awal dan
    // batas akhirnya, masing-masing O(log n), tanpa menelusuri isi di antaranya.
    @Override
    public HasilPencarian cariSemua(Reservasi[] data, String negara) {
        Penghitung p = new Penghitung();
        int awal = batasAwal(data, negara, 0, data.length, p);
        int akhir = batasAkhir(data, negara, awal, data.length, p);
        int[] indeks = new int[akhir - awal];
        for (int i = 0; i < indeks.length; i++) {
            indeks[i] = awal + i;
        }
        return new HasilPencarian(indeks, p.langkah);
    }

    // Indeks pertama yang negaranya >= target.
    private int batasAwal(Reservasi[] data, String negara, int kiri, int kanan, Penghitung p) {
        if (kiri == kanan) {
            return kiri;
        }
        int tengah = kiri + (kanan - kiri) / 2;
        p.langkah++;
        if (data[tengah].negara().compareTo(negara) < 0) {
            return batasAwal(data, negara, tengah + 1, kanan, p);
        }
        return batasAwal(data, negara, kiri, tengah, p);
    }

    // Indeks pertama yang negaranya > target.
    private int batasAkhir(Reservasi[] data, String negara, int kiri, int kanan, Penghitung p) {
        if (kiri == kanan) {
            return kiri;
        }
        int tengah = kiri + (kanan - kiri) / 2;
        p.langkah++;
        if (data[tengah].negara().compareTo(negara) <= 0) {
            return batasAkhir(data, negara, tengah + 1, kanan, p);
        }
        return batasAkhir(data, negara, kiri, tengah, p);
    }
}
