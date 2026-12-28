package hotel.algoritma;

// Hasil pencarian pada sebuah array:
// - indeks: posisi data yang cocok (panjang 0 berarti tidak ditemukan)
// - langkah: jumlah elemen yang dibandingkan dengan target
public record HasilPencarian(int[] indeks, long langkah) {

    private static final int[] KOSONG = new int[0];

    public static HasilPencarian satu(int indeks, long langkah) {
        return new HasilPencarian(indeks < 0 ? KOSONG : new int[] {indeks}, langkah);
    }

    public boolean ditemukan() {
        return indeks.length > 0;
    }
}
