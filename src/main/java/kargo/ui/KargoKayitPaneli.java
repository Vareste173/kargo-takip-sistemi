package kargo.ui;

import java.awt.BorderLayout;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import kargo.kargo.Kargo;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoHareketi;
import kargo.kargo.KargoListeleyebilir;
import kargo.kargo.KargoOzelligi;
import kargo.kargo.Konum;

public class KargoKayitPaneli extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] SUTUNLAR = {
        "Takip numarası", "Gönderici", "Gönderici telefonu",
        "Alıcı", "Alıcı telefonu", "Özellikler",
        "Varış şubesi", "Durum", "Şube"
    };

    private final KargoListeleyebilir kargoYonetimi;
    private final KargoGorevlisi gorevli;
    private final DefaultTableModel model = new DefaultTableModel(SUTUNLAR, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int satir, int sutun) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int sutun) {
            return String.class;
        }
    };
    private final JTable tablo = new JTable(model);
    private final TableRowSorter<DefaultTableModel> siralayici =
            new TableRowSorter<>(model);
    private final JTextField arama = new JTextField(22);

    public KargoKayitPaneli(
            KargoListeleyebilir kargoYonetimi,
            KargoGorevlisi gorevli) {
        if (kargoYonetimi == null) {
            throw new IllegalArgumentException("Kargo yönetimi boş olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        this.kargoYonetimi = kargoYonetimi;
        this.gorevli = gorevli;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel aracCubugu = new JPanel(new BorderLayout(8, 0));
        arama.setToolTipText("Takip no, kişi, telefon veya şubeyle filtrele");
        aracCubugu.add(arama, BorderLayout.CENTER);
        JButton yenile = new JButton("Yenile");
        yenile.addActionListener(e -> yenile());
        aracCubugu.add(yenile, BorderLayout.EAST);
        add(aracCubugu, BorderLayout.NORTH);

        tablo.setAutoCreateRowSorter(false);
        tablo.setRowSorter(siralayici);
        tablo.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tablo.setFillsViewportHeight(true);
        int[] sutunGenislikleri = {150, 150, 130, 150, 130, 180, 180, 180, 250};
        for (int i = 0; i < sutunGenislikleri.length; i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(sutunGenislikleri[i]);
        }
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        arama.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrele();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrele();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrele();
            }
        });
        yenile();
    }

    public void yenile() {
        List<Kargo> kargolar = kargoYonetimi.tumKargalariGetir();
        model.setRowCount(0);
        for (Kargo kargo : kargolar) {
            if (!ayniSube(kargo.getGuncelKonum(), gorevli.getGorevSubesi())) {
                continue;
            }
            List<KargoHareketi> hareketler = kargo.getHareketler();
            KargoHareketi sonHareket = hareketler.get(hareketler.size() - 1);
            model.addRow(new Object[] {
                kargo.getTakipNo(),
                kargo.getGonderici().getAdSoyad(),
                kargo.getGonderici().getTelefon(),
                kargo.getAlici().getAdSoyad(),
                kargo.getAlici().getTelefon(),
                String.join(", ", kargo.getOzellikler().stream()
                        .map(KargoOzelligi::toString)
                        .toList()),
                kargo.getVarisKonumu() == null
                        ? "Belirtilmedi"
                        : kargo.getVarisKonumu().getSubeAdi(),
                kargo.getGuncelDurum().toString(),
                sonHareket.getKonum().getSehir()
                        + " / " + sonHareket.getKonum().getIlce()
                        + " / " + sonHareket.getKonum().getSubeAdi()
            });
        }
        filtrele();
    }

    private static boolean ayniSube(Konum birinci, Konum ikinci) {
        return birinci.getSehir().equals(ikinci.getSehir())
                && birinci.getIlce().equals(ikinci.getIlce())
                && birinci.getSubeAdi().equals(ikinci.getSubeAdi());
    }

    private void filtrele() {
        String aranan = arama.getText().trim();
        siralayici.setRowFilter(aranan.isEmpty()
                ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(aranan)));
    }
}
