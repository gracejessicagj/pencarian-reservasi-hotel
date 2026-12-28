package hotel.algoritma;

import hotel.data.Reservasi;

// Kontrak bersama (Strategy Pattern). Pemanggil hanya mengenal interface ini,
// sehingga algoritma dapat ditukar tanpa mengubah kode pemanggil.
//
// Satu langkah = satu elemen data dibandingkan dengan target.
public interface SearchStrategy {

    String nama();

    // true bila data harus terurut menaik berdasarkan negara sebelum dicari.
    boolean perluTerurut();

    // Mencari satu reservasi yang cocok, lalu berhenti. Dipakai pada pengujian kompleksitas.
    HasilPencarian cariSatu(Reservasi[] data, String negara);

    // Mencari seluruh reservasi yang cocok. Dipakai pada fitur aplikasi.
    HasilPencarian cariSemua(Reservasi[] data, String negara);
}
