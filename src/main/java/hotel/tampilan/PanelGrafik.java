package hotel.tampilan;

import hotel.pengujian.Pengujian;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

// Grafik garis: tiga panel (best, average, worst), masing-masing Linear vs Binary.
public final class PanelGrafik extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color LINEAR = new Color(0xC2, 0x41, 0x0C);
    private static final Color BINARY = new Color(0x1D, 0x4E, 0x89);
    private static final Color REDUP = new Color(0x6B, 0x72, 0x80);
    private static final Color GARIS = new Color(0xE5, 0xE7, 0xEB);
    private static final String[] SKENARIO = {"Best case", "Average case", "Worst case"};

    private transient Pengujian.Baris[] data;
    private boolean modeWaktu = true;

    public PanelGrafik() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(1000, 340));
    }

    public void tampilkan(Pengujian.Baris[] data, boolean modeWaktu) {
        this.data = data;
        this.modeWaktu = modeWaktu;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        gambar(g2, getWidth(), getHeight(), data, modeWaktu);
        g2.dispose();
    }

    // Menyimpan grafik sebagai PNG resolusi tinggi untuk laporan.
    public static void simpanPng(Pengujian.Baris[] data, boolean modeWaktu, Path berkas) throws IOException {
        int lebar = 1000;
        int tinggi = 360;
        int skala = 2;
        BufferedImage gambar = new BufferedImage(lebar * skala, tinggi * skala, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = gambar.createGraphics();
        g2.scale(skala, skala);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, lebar, tinggi);
        gambar(g2, lebar, tinggi, data, modeWaktu);
        g2.dispose();
        ImageIO.write(gambar, "png", berkas.toFile());
    }

    private static void gambar(Graphics2D g, int lebar, int tinggi, Pengujian.Baris[] data, boolean modeWaktu) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setFont(Gaya.huruf(Font.PLAIN, 13));
        if (data == null) {
            g.setColor(REDUP);
            String pesan = "Belum ada hasil. Tekan \"Jalankan pengujian\" untuk mulai mengukur.";
            g.drawString(pesan, (lebar - g.getFontMetrics().stringWidth(pesan)) / 2, tinggi / 2);
            return;
        }
        legenda(g, 24, 24, LINEAR, "Linear Search", false);
        legenda(g, 160, 24, BINARY, "Binary Search", true);
        g.setColor(REDUP);
        String satuan = modeWaktu ? "Sumbu Y: waktu per pencarian (nanodetik)" : "Sumbu Y: jumlah langkah per pencarian";
        g.drawString(satuan, lebar - 24 - g.getFontMetrics().stringWidth(satuan), 24);

        int lebarPanel = lebar / 3;
        for (int k = 0; k < 3; k++) {
            panel(g, k * lebarPanel, 44, lebarPanel, tinggi - 44, data, k, modeWaktu);
        }
    }

    private static void legenda(Graphics2D g, int x, int y, Color warna, String teks, boolean kotak) {
        g.setColor(warna);
        g.setStroke(new BasicStroke(2.2f));
        g.draw(new Line2D.Double(x, y - 4, x + 24, y - 4));
        penanda(g, x + 12, y - 4, kotak);
        g.setColor(Gaya.TEKS);
        g.drawString(teks, x + 31, y);
    }

    private static void penanda(Graphics2D g, double x, double y, boolean kotak) {
        if (kotak) {
            g.fill(new Rectangle2D.Double(x - 3.2, y - 3.2, 6.4, 6.4));
        } else {
            g.fill(new Ellipse2D.Double(x - 3.6, y - 3.6, 7.2, 7.2));
        }
    }

    private static void panel(Graphics2D g, int x0, int y0, int w, int h,
                              Pengujian.Baris[] data, int k, boolean modeWaktu) {
        int kiri = x0 + 58;
        int kanan = x0 + w - 18;
        int atas = y0 + 30;
        int bawah = y0 + h - 46;
        double maks = 0;
        for (Pengujian.Baris b : data) {
            maks = Math.max(maks, Math.max(nilai(b.linear()[k], modeWaktu), nilai(b.binary()[k], modeWaktu)));
        }
        double jarak = jarakRapi(maks / 4);
        double batas = jarak * Math.ceil(maks * 1.05 / jarak);

        Font biasa = g.getFont();
        g.setColor(Gaya.TEKS);
        g.setFont(biasa.deriveFont(Font.BOLD, 14f));
        g.drawString(SKENARIO[k], kiri, y0 + 18);

        g.setFont(biasa.deriveFont(11.5f));
        FontMetrics fm = g.getFontMetrics();
        g.setStroke(new BasicStroke(1f));
        int banyak = (int) Math.round(batas / jarak);
        for (int i = 0; i <= banyak; i++) {
            double v = i * jarak;
            double y = bawah - v / batas * (bawah - atas);
            g.setColor(i == 0 ? REDUP : GARIS);
            g.draw(new Line2D.Double(kiri, y, kanan, y));
            g.setColor(REDUP);
            String t = jarak < 1 ? Gaya.desimal(v) : Gaya.bulat(Math.round(v));
            g.drawString(t, kiri - 8 - fm.stringWidth(t), (float) y + 4);
        }
        for (int i = 0; i < data.length; i++) {
            int n = data[i].n();
            if (n == 100 || n % 200 == 0) {
                String t = String.valueOf(n);
                g.drawString(t, (float) (posX(n, kiri, kanan) - fm.stringWidth(t) / 2.0), bawah + 17);
            }
        }
        String label = "Ukuran data (n)";
        g.drawString(label, (kiri + kanan - fm.stringWidth(label)) / 2, bawah + 36);

        seri(g, data, k, modeWaktu, true, kiri, kanan, atas, bawah, batas);
        seri(g, data, k, modeWaktu, false, kiri, kanan, atas, bawah, batas);
        if (berimpit(data, k, modeWaktu)) {
            double y = bawah - nilai(data[0].linear()[k], modeWaktu) / batas * (bawah - atas);
            g.setColor(REDUP);
            g.drawString("Kedua garis berimpit", (float) posX(100, kiri, kanan), (float) y - 12);
        }
        g.setFont(biasa);
    }

    // true bila nilai kedua algoritma sama di semua ukuran data, sehingga garisnya bertumpuk.
    private static boolean berimpit(Pengujian.Baris[] data, int k, boolean modeWaktu) {
        for (Pengujian.Baris b : data) {
            if (nilai(b.linear()[k], modeWaktu) != nilai(b.binary()[k], modeWaktu)) {
                return false;
            }
        }
        return true;
    }

    private static void seri(Graphics2D g, Pengujian.Baris[] data, int k, boolean modeWaktu, boolean linear,
                             int kiri, int kanan, int atas, int bawah, double batas) {
        g.setColor(linear ? LINEAR : BINARY);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D garis = new Path2D.Double();
        for (int i = 0; i < data.length; i++) {
            double v = nilai(linear ? data[i].linear()[k] : data[i].binary()[k], modeWaktu);
            double x = posX(data[i].n(), kiri, kanan);
            double y = bawah - v / batas * (bawah - atas);
            if (i == 0) {
                garis.moveTo(x, y);
            } else {
                garis.lineTo(x, y);
            }
            penanda(g, x, y, !linear);
        }
        g.draw(garis);
    }

    private static double nilai(Pengujian.Ukur u, boolean modeWaktu) {
        return modeWaktu ? u.nano() : u.langkah();
    }

    private static double posX(int n, int kiri, int kanan) {
        return kiri + 10 + (n - 100) / 900.0 * (kanan - kiri - 22);
    }

    private static double jarakRapi(double kasar) {
        double pangkat = Math.pow(10, Math.floor(Math.log10(kasar)));
        double sisa = kasar / pangkat;
        double rapi = sisa <= 1 ? 1 : sisa <= 2 ? 2 : sisa <= 5 ? 5 : 10;
        return rapi * pangkat;
    }
}
