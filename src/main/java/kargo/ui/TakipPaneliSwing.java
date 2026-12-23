package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoHareketi;
import kargo.takip.KargoSorgulanabilir;
import kargo.takip.TakipGorunumu;

/**
 * Müşterinin takip numarasıyla kargosunu sorguladığı pencere paneli.
 * İş kurallarını bilmez, yalnızca {@link KargoSorgulanabilir} arayüzünü kullanır.
 */
public class TakipPaneliSwing extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color BASARI_RENGI = new Color(0x2E7D32);
    private static final Color HATA_RENGI = new Color(0xC62828);
    private static final DateTimeFormatter TARIH_BICIMI =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final transient KargoSorgulanabilir sorgu;
    private final boolean teslimKoduGoster;
    private final JTextField takipNoAlani = new JTextField(20);
    private final JTextArea sonuc = new JTextArea(12, 40);
    private final JLabel durumEtiketi = new JLabel(" ");

    public TakipPaneliSwing(KargoSorgulanabilir sorgu) {
        this(sorgu, false);
    }

    public TakipPaneliSwing(KargoSorgulanabilir sorgu, boolean teslimKoduGoster) {
        if (sorgu == null) {
            throw new IllegalArgumentException("Sorgu servisi boş olamaz.");
        }
        this.sorgu = sorgu;
        this.teslimKoduGoster = teslimKoduGoster;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(ustPanel(), BorderLayout.NORTH);

        sonuc.setEditable(false);
        add(new JScrollPane(sonuc), BorderLayout.CENTER);

        add(durumEtiketi, BorderLayout.SOUTH);
    }

    private JPanel ustPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridy = 0;

        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Takip numarası"), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        panel.add(takipNoAlani, c);

        JButton sorgula = new JButton("Sorgula");
        sorgula.addActionListener(e -> sorgula());
        takipNoAlani.addActionListener(e -> sorgula());
        c.gridx = 2;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        panel.add(sorgula, c);

        return panel;
    }

    private void sorgula() {
        String takipNo = takipNoAlani.getText().trim();
        if (takipNo.isEmpty()) {
            sonuc.setText("");
            hata("Lütfen bir takip numarası girin.");
            return;
        }

        try {
            TakipGorunumu gorunum = sorgu.takipBilgisiGetir(takipNo);
            sonuc.setText(metneCevir(gorunum));
            sonuc.setCaretPosition(0);
            basari("Kargo bulundu.");
        } catch (KargoBulunamadiException ex) {
            sonuc.setText("");
            hata(ex.getMessage());
        }
    }

    private String metneCevir(TakipGorunumu gorunum) {
        StringBuilder sb = new StringBuilder();
        sb.append("Takip No      : ").append(gorunum.getTakipNo()).append("\n");
        sb.append("Gönderici     : ").append(gorunum.getGondericiAdi()).append("\n");
        sb.append("Alıcı         : ").append(gorunum.getAliciAdi()).append("\n");
        sb.append("Güncel durum  : ").append(gorunum.getGuncelDurum()).append("\n");
        if (teslimKoduGoster && gorunum.getTeslimKodu() != null) {
            sb.append("Teslim kodu   : ").append(gorunum.getTeslimKodu()).append("\n");
        }
        sb.append("\nHareket geçmişi:\n");

        for (KargoHareketi hareket : gorunum.getHareketGecmisi()) {
            sb.append(" - ").append(hareket.getZaman().format(TARIH_BICIMI))
                    .append(" | ").append(hareket.getDurum())
                    .append(" | ").append(hareket.getKonum().getSehir())
                    .append(" / ").append(hareket.getKonum().getSubeAdi())
                    .append(" | ").append(hareket.getAciklama())
                    .append("\n");
        }
        return sb.toString();
    }

    private void basari(String mesaj) {
        durumEtiketi.setForeground(BASARI_RENGI);
        durumEtiketi.setText(mesaj);
    }

    private void hata(String mesaj) {
        durumEtiketi.setForeground(HATA_RENGI);
        durumEtiketi.setText("Hata: " + mesaj);
    }
}
