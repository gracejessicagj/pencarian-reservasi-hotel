package hotel.tampilan;

import hotel.algoritma.LayananPencarian;
import hotel.algoritma.PengurutNegara;
import hotel.algoritma.SearchStrategy;
import hotel.data.NamaNegara;
import hotel.data.PembacaCsv;
import hotel.data.PengambilSampel;
import hotel.data.Reservasi;
import hotel.pengujian.Pengujian;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;

// Tab "Cari reservasi": memilih negara, algoritma, dan jumlah data, lalu menampilkan hasilnya.
final class TabPencarian {

    private static final String BELUM_ADA = "-";

    private final PembacaCsv.Dataset dataset;
    private final SearchStrategy[] strategi;
    private final LayananPencarian layanan;

    private final JPanel panel = Gaya.panelTab();
    private final JComboBox<String> pilihNegara = new JComboBox<>();
    private final JComboBox<String> pilihAlgoritma = new JComboBox<>();
    private final JComboBox<String> pilihUkuran = new JComboBox<>();
    private final JButton tombolCari = new JButton("Cari");
    private final JLabel nilaiDitemukan = new JLabel(BELUM_ADA);
    private final JLabel nilaiLangkah = new JLabel(BELUM_ADA);
    private final JLabel nilaiWaktu = new JLabel(BELUM_ADA);
    private final JLabel nilaiUrut = new JLabel(BELUM_ADA);
    private final JLabel status = Gaya.keterangan(" ");
    private final ModelReservasi model = new ModelReservasi();

    // Keterangan data yang sedang dipakai, mis. "Data aktif: 1.000 reservasi dari 50 negara."
    private String infoData = "";
    // Negara yang hasilnya sedang tampil; null bila belum ada hasil.
    private String negaraTampil;

    TabPencarian(PembacaCsv.Dataset dataset, SearchStrategy[] strategi) {
        this.dataset = dataset;
        this.strategi = strategi;
        this.layanan = new LayananPencarian(strategi[0]);
        isiPilihan();
        susunPanel();
        gantiData();
        pasangAksi();
    }

    JPanel panel() {
        return panel;
    }

    // Tombol yang ikut ditekan saat pengguna menekan Enter.
    JButton tombolUtama() {
        return tombolCari;
    }

    private void isiPilihan() {
        for (SearchStrategy s : strategi) {
            pilihAlgoritma.addItem(s.nama());
        }
        for (int n : Pengujian.UKURAN) {
            pilihUkuran.addItem(Gaya.bulat(n));
        }
        pilihUkuran.addItem("Semua (" + Gaya.bulat(dataset.data().length) + ")");
        pilihUkuran.setSelectedIndex(pilihUkuran.getItemCount() - 1);
        pilihUkuran.setMaximumRowCount(pilihUkuran.getItemCount());
        pilihNegara.setEditable(true);
        pilihNegara.setMaximumRowCount(16);
        pilihNegara.setSelectedItem(NamaNegara.label("PRT"));
    }

    private void susunPanel() {
        JPanel kontrol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kontrol.setOpaque(false);
        kontrol.setAlignmentX(Component.LEFT_ALIGNMENT);
        kontrol.add(Gaya.isian("Negara asal tamu", pilihNegara, 272));
        kontrol.add(Gaya.isian("Algoritma", pilihAlgoritma, 200));
        kontrol.add(Gaya.isian("Jumlah data", pilihUkuran, 152));
        kontrol.add(Gaya.isian(" ", tombolCari, 96));

        JPanel angka = new JPanel(new GridLayout(1, 4, 12, 0));
        angka.setOpaque(false);
        angka.setAlignmentX(Component.LEFT_ALIGNMENT);
        angka.add(Gaya.kartu("Reservasi ditemukan", nilaiDitemukan));
        angka.add(Gaya.kartu("Langkah pencarian", nilaiLangkah));
        angka.add(Gaya.kartu("Waktu satu pencarian", nilaiWaktu));
        angka.add(Gaya.kartu("Langkah pengurutan awal", nilaiUrut));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.add(kontrol);
        atas.add(Box.createVerticalStrut(16));
        atas.add(angka);
        atas.add(Box.createVerticalStrut(16));

        status.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(Gaya.gulir(Gaya.tabel(model, SwingConstants.LEFT)), BorderLayout.CENTER);
        panel.add(status, BorderLayout.SOUTH);
    }

    private void pasangAksi() {
        tombolCari.addActionListener(e -> cari());
        pilihAlgoritma.addItemListener(saatDipilih(() -> {
            layanan.setStrategi(strategi[pilihAlgoritma.getSelectedIndex()]);
            kosongkanHasil();
        }));
        pilihUkuran.addItemListener(saatDipilih(this::gantiData));
        pilihNegara.addItemListener(saatDipilih(() -> {
            String negara = negaraDiketik();
            if (negara == null || !negara.equals(negaraTampil)) {
                kosongkanHasil();
            }
        }));
    }

    private static ItemListener saatDipilih(Runnable aksi) {
        return e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                aksi.run();
            }
        };
    }

    // Memakai sampel sebanyak n atau seluruh data, sesuai pilihan "Jumlah data".
    private void gantiData() {
        int i = pilihUkuran.getSelectedIndex();
        Reservasi[] data = i < Pengujian.UKURAN.length
                ? PengambilSampel.ambil(dataset.data(), Pengujian.UKURAN[i], Pengujian.SEED)
                : dataset.data();
        layanan.setData(data);

        String[] kode = PengurutNegara.negaraUnik(PengurutNegara.urutkan(data).data());
        Object ketikan = pilihNegara.getEditor().getItem();
        DefaultComboBoxModel<String> daftar = new DefaultComboBoxModel<>();
        for (String k : kode) {
            daftar.addElement(NamaNegara.label(k));
        }
        pilihNegara.setModel(daftar);
        pilihNegara.setSelectedItem(ketikan);

        infoData = "Data aktif: " + Gaya.bulat(data.length) + " reservasi dari " + kode.length + " negara. "
                + Gaya.bulat(dataset.negaraKosong()) + " baris tanpa negara tidak disertakan.";
        kosongkanHasil();
    }

    // Angka lama dihapus supaya tidak terbaca sebagai hasil dari pilihan yang baru.
    private void kosongkanHasil() {
        negaraTampil = null;
        nilaiDitemukan.setText(BELUM_ADA);
        nilaiLangkah.setText(BELUM_ADA);
        nilaiWaktu.setText(BELUM_ADA);
        nilaiUrut.setText(BELUM_ADA);
        model.isi(new Reservasi[0]);
        status.setText(infoData);
    }

    private String negaraDiketik() {
        return NamaNegara.cariKode(String.valueOf(pilihNegara.getEditor().getItem()));
    }

    private void cari() {
        String negara = negaraDiketik();
        if (negara == null) {
            JOptionPane.showMessageDialog(panel,
                    "Negara itu tidak dikenali.\n"
                            + "Pilih dari daftar, atau ketik nama negara atau kode tiga huruf seperti PRT.",
                    "Negara tidak dikenali", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        LayananPencarian.Laporan hasil = layanan.cari(negara);
        negaraTampil = negara;
        pilihNegara.setSelectedItem(NamaNegara.label(negara));

        int jumlah = hasil.cocok().length;
        model.isi(hasil.cocok());
        nilaiDitemukan.setText(Gaya.bulat(jumlah));
        nilaiLangkah.setText(Gaya.bulat(hasil.langkah()));
        nilaiWaktu.setText(Gaya.waktu(hasil.waktuNano()));

        String asal = NamaNegara.sebutan(negara);
        String teks = jumlah == 0
                ? "Tidak ada reservasi dari " + asal + " pada data aktif."
                : Gaya.bulat(jumlah) + " reservasi dari " + asal + " ditemukan.";
        if (hasil.mengurutkan()) {
            nilaiUrut.setText(Gaya.bulat(hasil.langkahUrut()));
            teks += " Data diurutkan lebih dulu selama " + Gaya.waktu(hasil.waktuUrutNano())
                    + "; pencarian berikutnya tidak perlu mengurutkan lagi.";
        } else {
            nilaiUrut.setText(strategi[pilihAlgoritma.getSelectedIndex()].perluTerurut()
                    ? "sudah terurut" : "tidak perlu");
        }
        status.setText(teks);
    }

    private static final class ModelReservasi extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private static final String[] KOLOM = {
            "No. baris data", "Negara", "Hotel", "Tahun tiba", "Bulan tiba", "Tanggal tiba"};
        private transient Reservasi[] data = new Reservasi[0];

        void isi(Reservasi[] data) {
            this.data = data;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return data.length;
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
            Reservasi r = data[baris];
            return switch (kolom) {
                case 0 -> r.nomor();
                case 1 -> r.negara();
                case 2 -> r.hotel();
                case 3 -> r.tahun();
                case 4 -> r.bulan();
                default -> r.tanggal();
            };
        }
    }
}
