package hotel.tampilan;

import hotel.algoritma.SearchStrategy;
import hotel.data.PembacaCsv;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

// Jendela aplikasi yang berisi tab pencarian dan tab pengujian.
public final class JendelaUtama {

    private JendelaUtama() {
    }

    public static JFrame buat(PembacaCsv.Dataset dataset, SearchStrategy[] strategi, Path folderHasil) {
        TabPencarian pencarian = new TabPencarian(dataset, strategi);
        TabPengujian pengujian = new TabPengujian(dataset.data(), folderHasil);

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(Gaya.huruf(Font.PLAIN, 13));
        tab.addTab("Cari reservasi", pencarian.panel());
        tab.addTab("Pengujian", pengujian.panel());
        JPanel isi = new JPanel(new BorderLayout());
        isi.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        isi.add(tab);

        JFrame jendela = new JFrame("Pencarian Reservasi Hotel");
        jendela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jendela.setContentPane(isi);
        jendela.getRootPane().setDefaultButton(pencarian.tombolUtama());
        jendela.setSize(1080, 720);
        jendela.setMinimumSize(new Dimension(960, 660));
        jendela.setLocationRelativeTo(null);
        return jendela;
    }
}
