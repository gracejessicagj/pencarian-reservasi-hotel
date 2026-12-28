package hotel.tampilan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;

// Warna, huruf, format angka, dan komponen yang dipakai bersama oleh kedua tab.
final class Gaya {

    static final Color LATAR = new Color(0xF7, 0xF8, 0xFA);
    static final Color TEKS = new Color(0x1F, 0x29, 0x37);
    static final Color REDUP = new Color(0x5B, 0x64, 0x72);
    static final Color GARIS = new Color(0xDD, 0xE1, 0xE7);
    // Tinggi kotak pilihan dan tombol. Kelipatan 4 supaya tetap bulat pada skala layar
    // 125%, 150%, dan 175%; bila tidak, garis bawah kotaknya terpotong.
    static final int TINGGI = 32;

    private static final Locale INDONESIA = Locale.forLanguageTag("id");

    private Gaya() {
    }

    static Font huruf(int jenis, int ukuran) {
        return new Font("Segoe UI", jenis, ukuran);
    }

    // ---------------------------------------------------------------- angka

    // Bilangan bulat dengan titik ribuan, mis. 118.902.
    static String bulat(long nilai) {
        return String.format(INDONESIA, "%,d", nilai);
    }

    // Satu angka di belakang koma, mis. 276,5.
    static String desimal(double nilai) {
        return String.format(INDONESIA, "%,.1f", nilai);
    }

    // Waktu dengan satuan yang sesuai besarnya, mis. 39,3 ns; 2,2 µs; 1,36 ms.
    static String waktu(double nano) {
        if (nano < 1_000) {
            return String.format(INDONESIA, "%.1f ns", nano);
        }
        if (nano < 1_000_000) {
            return String.format(INDONESIA, "%.1f µs", nano / 1e3);
        }
        return String.format(INDONESIA, "%,.2f ms", nano / 1e6);
    }

    // ---------------------------------------------------------------- komponen

    static JPanel panelTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(LATAR);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        return p;
    }

    static JLabel keterangan(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(huruf(Font.PLAIN, 12));
        l.setForeground(REDUP);
        return l;
    }

    static void ukuran(JComponent komponen, int lebar) {
        komponen.setFont(huruf(komponen instanceof JButton ? Font.BOLD : Font.PLAIN, 13));
        komponen.setPreferredSize(new Dimension(lebar, TINGGI));
        komponen.setMaximumSize(new Dimension(lebar, TINGGI));
    }

    // Label kecil di atas sebuah kotak pilihan atau tombol.
    static JPanel isian(String label, JComponent komponen, int lebar) {
        JLabel l = keterangan(label);
        l.setLabelFor(komponen);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        ukuran(komponen, lebar);
        komponen.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(komponen);
        return p;
    }

    // Kartu putih berisi satu angka besar.
    static JPanel kartu(String label, JLabel nilai) {
        nilai.setFont(huruf(Font.BOLD, 22));
        nilai.setForeground(TEKS);
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        p.add(keterangan(label), BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    // Tabel hanya-baca. perataan berlaku untuk judul kolom dan isinya.
    static JTable tabel(TableModel model, int perataan) {
        JTable t = new JTable(model);
        t.setFont(huruf(Font.PLAIN, 13));
        t.setRowHeight(25);
        t.setShowVerticalLines(false);
        t.setGridColor(GARIS);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(huruf(Font.BOLD, 12));
        t.getTableHeader().setReorderingAllowed(false);
        if (t.getTableHeader().getDefaultRenderer() instanceof DefaultTableCellRenderer judul) {
            judul.setHorizontalAlignment(perataan);
        }
        DefaultTableCellRenderer isi = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                           boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tabel, nilai, dipilih, false, baris, kolom);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
        isi.setHorizontalAlignment(perataan);
        t.setDefaultRenderer(Object.class, isi);
        return t;
    }

    static JScrollPane gulir(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createLineBorder(GARIS));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }
}
