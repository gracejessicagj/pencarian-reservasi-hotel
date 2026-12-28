package hotel.algoritma;

import hotel.data.Reservasi;

// Linear Search iteratif: memeriksa elemen satu per satu dari indeks 0.
public final class LinearSearch implements SearchStrategy {

    @Override
    public String nama() {
        return "Linear Search (iteratif)";
    }

    @Override
    public boolean perluTerurut() {
        return false;
    }

    // Best O(1), worst O(n).
    @Override
    public HasilPencarian cariSatu(Reservasi[] data, String negara) {
        long langkah = 0;
        for (int i = 0; i < data.length; i++) {
            langkah++;
            if (data[i].negara().equals(negara)) {
                return HasilPencarian.satu(i, langkah);
            }
        }
        return HasilPencarian.satu(-1, langkah);
    }

    // Selalu n langkah: data tidak terurut, jadi kecocokan bisa berada di mana saja.
    @Override
    public HasilPencarian cariSemua(Reservasi[] data, String negara) {
        int[] cocok = new int[data.length];
        int jumlah = 0;
        long langkah = 0;
        for (int i = 0; i < data.length; i++) {
            langkah++;
            if (data[i].negara().equals(negara)) {
                cocok[jumlah] = i;
                jumlah++;
            }
        }
        int[] indeks = new int[jumlah];
        for (int i = 0; i < jumlah; i++) {
            indeks[i] = cocok[i];
        }
        return new HasilPencarian(indeks, langkah);
    }
}
