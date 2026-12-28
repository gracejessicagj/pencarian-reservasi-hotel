package hotel.tampilan;

import hotel.data.Reservasi;
import hotel.pengujian.Pengujian;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.AbstractTableModel;

// Tab "Pengujian": menjalankan pengujian, menampilkan grafik dan tabelnya, lalu menyimpannya.
final class TabPengujian {

    private final Reservasi[] dataset;
    private final Path folderHasil;

    private final JPanel panel = Gaya.panelTab();
    private final JButton tombolJalankan = new JButton("Jalankan pengujian");
    private final JButton tombolSimpan = new JButton("Simpan hasil");
    private final JComboBox<String> pilihTampilan = new JComboBox<>(new String[] {"Waktu eksekusi", "Jumlah langkah"});
    private final JLabel keterangan = Gaya.keterangan(
            "n = 100 s.d. 1.000, " + Pengujian.BANYAK_SAMPEL + " sampel per ukuran");
    private final JProgressBar kemajuan = new JProgressBar(0, 100);
    private final PanelGrafik grafik = new PanelGrafik();
    private final ModelUji model = new ModelUji();

    private Pengujian.Baris[] hasil;

    TabPengujian(Reservasi[] dataset, Path folderHasil) {
        this.dataset = dataset;
        this.folderHasil = folderHasil;
        susunPanel();
        tombolSimpan.setEnabled(false);
        tombolJalankan.addActionListener(e -> jalankan());
        tombolSimpan.addActionListener(e -> simpan());
        pilihTampilan.addActionListener(e -> tampilkan());
    }

    JPanel panel() {
        return panel;
    }

    private void susunPanel() {
        Gaya.ukuran(tombolJalankan, 172);
        Gaya.ukuran(tombolSimpan, 128);
        Gaya.ukuran(pilihTampilan, 152);
        kemajuan.setPreferredSize(new Dimension(160, 16));
        kemajuan.setVisible(false);

        JPanel kontrol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kontrol.setOpaque(false);
        kontrol.setBorder(BorderFactory.createEmptyBorder(0, -10, 14, 0));
        kontrol.add(tombolJalankan);
        kontrol.add(tombolSimpan);
        kontrol.add(pilihTampilan);
        kontrol.add(kemajuan);
        kontrol.add(keterangan);

        grafik.setBorder(BorderFactory.createLineBorder(Gaya.GARIS));
        JScrollPane tabel = Gaya.gulir(Gaya.tabel(model, SwingConstants.RIGHT));
        tabel.setPreferredSize(new Dimension(1000, 290));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        bawah.add(tabel);

        panel.add(kontrol, BorderLayout.NORTH);
        panel.add(grafik, BorderLayout.CENTER);
        panel.add(bawah, BorderLayout.SOUTH);
    }

    private void tampilkan() {
        boolean modeWaktu = pilihTampilan.getSelectedIndex() == 0;
        grafik.tampilkan(hasil, modeWaktu);
        model.isi(hasil, modeWaktu);
    }

    private void sibuk(boolean sibuk, String teks) {
        tombolJalankan.setEnabled(!sibuk);
        tombolSimpan.setEnabled(!sibuk && hasil != null);
        kemajuan.setVisible(sibuk);
        keterangan.setText(teks);
    }

    // Pengujian berjalan di thread lain supaya jendela tetap bisa dipakai.
    private void jalankan() {
        kemajuan.setIndeterminate(false);
        kemajuan.setValue(0);
        sibuk(true, "Sedang menguji...");
        new SwingWorker<Pengujian.Baris[], Integer>() {
            @Override
            protected Pengujian.Baris[] doInBackground() {
                return Pengujian.jalankan(dataset, this::publish);
            }

            @Override
            protected void process(List<Integer> persen) {
                kemajuan.setValue(persen.get(persen.size() - 1));
            }

            @Override
            protected void done() {
                try {
                    hasil = get();
                    tampilkan();
                    sibuk(false, "Selesai. " + Pengujian.BANYAK_SAMPEL + " sampel per ukuran data.");
                } catch (InterruptedException | ExecutionException e) {
                    gagal("Pengujian gagal", e);
                }
            }
        }.execute();
    }

    // Tiap penyimpanan memakai folder baru, jadi hasil sebelumnya tidak tertimpa.
    private void simpan() {
        String nama = "uji_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss"));
        Path folder = folderHasil.resolve(nama);
        kemajuan.setIndeterminate(true);
        sibuk(true, "Menguji seluruh data lalu menyimpan...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                PenyimpanHasil.simpan(folder, hasil, Pengujian.jalankanDataPenuh(dataset));
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    sibuk(false, "Tersimpan di folder " + folderHasil.getFileName().resolve(nama));
                } catch (InterruptedException | ExecutionException e) {
                    gagal("Hasil tidak dapat disimpan", e);
                }
            }
        }.execute();
    }

    private void gagal(String judul, Exception e) {
        sibuk(false, judul + ".");
        JOptionPane.showMessageDialog(panel, judul + ".\nRincian: " + e.getMessage(), judul, JOptionPane.ERROR_MESSAGE);
    }

    private static final class ModelUji extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] KOLOM = {"n", "Linear best", "Linear average", "Linear worst",
            "Binary best", "Binary average", "Binary worst", "Pengurutan awal"};
        private transient Pengujian.Baris[] data;
        private boolean modeWaktu = true;

        void isi(Pengujian.Baris[] data, boolean modeWaktu) {
            this.data = data;
            this.modeWaktu = modeWaktu;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return data == null ? 0 : data.length;
        }

        @Override
        public int getColumnCount() {
            return KOLOM.length;
        }

        @Override
        public String getColumnName(int kolom) {
            return KOLOM[kolom];
        }

        @Override
        public Object getValueAt(int baris, int kolom) {
            Pengujian.Baris b = data[baris];
            if (kolom == 0) {
                return Gaya.bulat(b.n());
            }
            if (kolom == 7) {
                return modeWaktu ? Gaya.waktu(b.nanoUrut()) : Gaya.desimal(b.langkahUrut());
            }
            Pengujian.Ukur u = kolom <= 3 ? b.linear()[kolom - 1] : b.binary()[kolom - 4];
            if (modeWaktu) {
                return Gaya.desimal(u.nano()) + " ns";
            }
            boolean rataRata = kolom == 2 || kolom == 5;
            return rataRata ? Gaya.desimal(u.langkah()) : Gaya.bulat(Math.round(u.langkah()));
        }
    }
}
