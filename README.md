# Pencarian Reservasi Hotel

Tugas Besar Analisis Kompleksitas Algoritma, soal nomor 21, kelas SE-49-01.

| Nama | NIM |
|---|---|
| Grace Jessica (ketua) | 103022530030 |
| Nadya Marifatin Imran | 103022500121 |
| M. Ezra Firsyabani N. | 103022400013 |

## Menjalankan

Butuh JDK 17 atau lebih baru.

- **NetBeans:** File > Open Project, pilih folder ini, lalu Run Project (F6). Saat pertama kali
  dijalankan, NetBeans mungkin mengunduh plugin Maven sehingga perlu internet.
- **Tanpa NetBeans:** klik dua kali `JALANKAN.bat`.

| Perintah | Fungsi |
|---|---|
| `JALANKAN.bat` | Membuka aplikasi |
| `JALANKAN.bat tes` | Menjalankan uji kebenaran |
| `JALANKAN.bat --uji hasil\ulang` | Mengulang pengujian, menyimpan CSV dan grafik ke folder `hasil\ulang` |

## Memakai aplikasi

1. Tab **Cari reservasi**: pilih atau ketik negara, pilih algoritma dan jumlah data, lalu tekan **Cari** atau Enter.
   Untuk mencoba negara yang tidak ada, ketik `ZZZ`.
2. Tab **Pengujian**: tekan **Jalankan pengujian** untuk memunculkan grafik dan tabel, lalu **Simpan hasil**
   untuk menyimpannya ke folder baru di dalam `hasil`.

Jumlah langkah di kedua tab memang bisa berbeda. Tab **Cari reservasi** mencari *semua* reservasi dari
sebuah negara (`cariSemua`), sedangkan tab **Pengujian** mencari *satu* reservasi lalu berhenti (`cariSatu`).

## Isi kode (`src/main/java/hotel`)

| Folder | Berkas | Isi |
|---|---|---|
| (utama) | `AplikasiUtama` | Titik masuk program dan daftar algoritma |
| `data` | `PembacaCsv` | Membaca CSV dan membersihkan kolom country |
| | `PengambilSampel` | Mengambil sampel acak n baris dari data asli |
| | `Reservasi`, `NamaNegara` | Satu baris reservasi; kode dan nama negara |
| `algoritma` | `SearchStrategy` | Kontrak bersama kedua algoritma |
| | `LinearSearch` | Linear Search iteratif |
| | `BinarySearch` | Binary Search rekursif |
| | `PengurutNegara` | Merge Sort untuk menyiapkan data Binary Search |
| | `LayananPencarian` | Pemanggil strategi |
| | `HasilPencarian`, `PengukurWaktu` | Bentuk hasil; pengukur waktu |
| `pengujian` | `Pengujian` | Skenario best, average, dan worst case |
| | `UjiKebenaran` | Uji kebenaran otomatis |
| `tampilan` | `JendelaUtama`, `TabPencarian`, `TabPengujian` | Jendela dan kedua tabnya |
| | `PanelGrafik`, `PenyimpanHasil`, `Gaya` | Grafik; penyimpan CSV dan PNG; warna dan huruf |

Laporan dan poster ada di folder `laporan`, hasil pengujian di folder `hasil`.

Dataset: https://www.kaggle.com/datasets/jessemostipak/hotel-booking-demand
