package hotel.data;

// Satu baris reservasi. Hanya kolom yang dipakai fitur pencarian yang disimpan.
public record Reservasi(int nomor, String hotel, String negara, int tahun, String bulan, int tanggal) {
}
