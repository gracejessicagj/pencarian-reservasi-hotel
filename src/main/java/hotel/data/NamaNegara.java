package hotel.data;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Menghubungkan kode negara tiga huruf (mis. PRT) dengan namanya dalam bahasa Indonesia.
public final class NamaNegara {

    private static final Locale INDONESIA = Locale.forLanguageTag("id");
    private static final Map<String, String> NAMA = new HashMap<>();

    static {
        for (String kode2 : Locale.getISOCountries()) {
            Locale negara = new Locale.Builder().setRegion(kode2).build();
            NAMA.put(negara.getISO3Country(), negara.getDisplayCountry(INDONESIA));
        }
        NAMA.put("TMP", "Timor Leste (kode lama)");
    }

    private NamaNegara() {
    }

    // Teks untuk daftar pilihan, mis. "PRT - Portugal". Kode yang tidak dikenal tampil apa adanya.
    public static String label(String kode) {
        String nama = NAMA.get(kode);
        return nama == null ? kode : kode + " - " + nama;
    }

    // Teks untuk kalimat, mis. "Portugal (PRT)".
    public static String sebutan(String kode) {
        String nama = NAMA.get(kode);
        return nama == null ? kode : nama + " (" + kode + ")";
    }

    // Mengubah tulisan pengguna menjadi kode negara. Yang diterima:
    // pilihan dari daftar ("PRT - Portugal"), nama negara ("portugal"),
    // awal nama yang hanya cocok dengan satu negara ("inggris"),
    // atau kode tiga huruf ("prt").
    // Mengembalikan null bila tulisannya tidak dikenali.
    public static String cariKode(String tulisan) {
        String teks = tulisan.trim().toLowerCase(INDONESIA);
        if (teks.matches("[a-z]{3} - .+")) {
            return teks.substring(0, 3).toUpperCase(Locale.ROOT);
        }
        String kodeMirip = null;
        int jumlahMirip = 0;
        for (Map.Entry<String, String> negara : NAMA.entrySet()) {
            String nama = negara.getValue().toLowerCase(INDONESIA);
            if (nama.equals(teks)) {
                return negara.getKey();
            }
            if (teks.length() > 3 && nama.startsWith(teks)) {
                kodeMirip = negara.getKey();
                jumlahMirip++;
            }
        }
        if (teks.matches("[a-z]{3}")) {
            return teks.toUpperCase(Locale.ROOT);
        }
        return jumlahMirip == 1 ? kodeMirip : null;
    }
}
