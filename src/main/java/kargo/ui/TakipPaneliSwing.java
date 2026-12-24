package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoHareketi;
import kargo.takip.KargoSorgulanabilir;
import kargo.takip.TakipGorunumu;

/**
 * Takip numarasıyla kargo sahibi, güncel durum ve hareket geçmişini sorgular.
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
    private final JPanel sonuc = new JPanel();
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

        sonuc.setLayout(new BoxLayout(sonuc, BoxLayout.Y_AXIS));
        sonuc.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(new JScrollPane(sonuc), BorderLayout.CENTER);

        add(durumEtiketi, BorderLayout.SOUTH);
    }

    private JPanel ustPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
        JPanel baslikAlani = new JPanel(new GridLayout(0, 1, 0, 4));
        JLabel baslik = new JLabel("Kargo Takip Sorgulama", SwingConstants.CENTER);
        baslik.setFont(baslik.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        JLabel altBaslik = new JLabel(
                "Takip numarasıyla gönderici, alıcı ve tüm kargo aşamalarını görüntüleyin.",
                SwingConstants.CENTER);
        altBaslik.setForeground(new Color(0x546E7A));
        baslikAlani.add(baslik);
        baslikAlani.add(altBaslik);
        panel.add(baslikAlani, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        form.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridy = 0;

        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        form.add(new JLabel("Takip numarası"), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        form.add(takipNoAlani, c);

        JButton sorgula = new JButton("Sorgula");
        sorgula.setBackground(new Color(0xE3F2FD));
        sorgula.addActionListener(e -> sorgula());
        takipNoAlani.addActionListener(e -> sorgula());
        c.gridx = 2;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        form.add(sorgula, c);

        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    private void sorgula() {
        String takipNo = takipNoAlani.getText().trim();
        if (takipNo.isEmpty()) {
            sonuc.removeAll();
            sonuc.revalidate();
            sonuc.repaint();
            hata("Lütfen bir takip numarası girin.");
            return;
        }

        try {
            TakipGorunumu gorunum = sorgu.takipBilgisiGetir(takipNo);
            akisGoster(gorunum);
            if (teslimKoduGoster && gorunum.getTeslimKodu() != null) {
                sonuc.add(Box.createVerticalStrut(8));
                sonuc.add(new JLabel("Teslim kodu: " + gorunum.getTeslimKodu()));
                sonuc.revalidate();
                sonuc.repaint();
            }
            basari("Kargo bulundu.");
        } catch (KargoBulunamadiException ex) {
            sonuc.removeAll();
            sonuc.revalidate();
            sonuc.repaint();
            hata(ex.getMessage());
        }
    }

    private void akisGoster(TakipGorunumu gorunum) {
        sonuc.removeAll();
        sonuc.add(takipOzeti(gorunum));
        sonuc.add(Box.createVerticalStrut(12));
        JLabel akisBasligi = new JLabel("Kargo hareketleri");
        akisBasligi.setFont(akisBasligi.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        akisBasligi.setAlignmentX(Component.LEFT_ALIGNMENT);
        sonuc.add(akisBasligi);
        sonuc.add(Box.createVerticalStrut(6));
        List<KargoHareketi> hareketler = gorunum.getHareketGecmisi();
        for (int i = 0; i < hareketler.size(); i++) {
            boolean guncel = i == hareketler.size() - 1;
            sonuc.add(hareketKarti(hareketler.get(i), i + 1, guncel));
            if (!guncel) {
                JLabel ok = new JLabel("↓");
                ok.setForeground(new Color(0x607D8B));
                ok.setAlignmentX(Component.LEFT_ALIGNMENT);
                ok.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 0));
                sonuc.add(ok);
            }
        }
        sonuc.revalidate();
        sonuc.repaint();
    }

    private JPanel takipOzeti(TakipGorunumu gorunum) {
        JPanel kart = new JPanel(new BorderLayout(8, 10));
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel baslik = new JPanel(new BorderLayout(8, 0));
        baslik.setOpaque(false);
        JLabel takip = new JLabel("Takip kodu: " + gorunum.getTakipNo());
        takip.setFont(takip.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        baslik.add(takip, BorderLayout.CENTER);
        JLabel durum = new JLabel(gorunum.getGuncelDurum().toString());
        durum.setForeground(BASARI_RENGI);
        durum.setFont(durum.getFont().deriveFont(java.awt.Font.BOLD));
        baslik.add(durum, BorderLayout.EAST);
        kart.add(baslik, BorderLayout.NORTH);

        JPanel guzergah = new JPanel(new GridLayout(1, 3, 8, 0));
        guzergah.setOpaque(false);
        guzergah.add(kisiKutusu("GÖNDERİCİ", gorunum.getGondericiAdi(),
                new Color(0xE3F2FD)));
        JLabel ok = new JLabel("→", SwingConstants.CENTER);
        ok.setFont(ok.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        guzergah.add(ok);
        guzergah.add(kisiKutusu("ALICI", gorunum.getAliciAdi(),
                new Color(0xFFF3E0)));
        kart.add(guzergah, BorderLayout.CENTER);
        return kart;
    }

    private JPanel kisiKutusu(String baslik, String ad, Color arkaPlan) {
        JPanel kutu = new JPanel(new GridLayout(0, 1, 2, 2));
        kutu.setBackground(arkaPlan);
        kutu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel etiket = new JLabel(baslik);
        etiket.setForeground(new Color(0x546E7A));
        etiket.setFont(etiket.getFont().deriveFont(java.awt.Font.BOLD, 11f));
        kutu.add(etiket);
        JLabel kisi = new JLabel(ad);
        kisi.setFont(kisi.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        kutu.add(kisi);
        return kutu;
    }

    private JPanel hareketKarti(KargoHareketi hareket, int sira, boolean guncel) {
        Color renk = guncel ? BASARI_RENGI : new Color(0x607D8B);
        Border cizgi = BorderFactory.createLineBorder(renk, guncel ? 2 : 1);
        JPanel kart = new JPanel(new BorderLayout(8, 0));
        kart.setBackground(guncel ? new Color(0xE8F5E9) : new Color(0xF5F7F8));
        kart.setBorder(BorderFactory.createCompoundBorder(
                cizgi, BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel numara = new JLabel(Integer.toString(sira), SwingConstants.CENTER);
        numara.setForeground(renk);
        numara.setFont(numara.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        kart.add(numara, BorderLayout.WEST);

        JPanel bilgi = new JPanel(new GridLayout(0, 1, 2, 2));
        bilgi.setOpaque(false);
        JLabel durum = new JLabel(
                hareket.getDurum().toString() + (guncel ? "  •  Güncel aşama" : ""));
        durum.setFont(durum.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        bilgi.add(durum);
        bilgi.add(new JLabel(hareket.getZaman().format(TARIH_BICIMI)
                + "  |  " + hareket.getKonum()));
        bilgi.add(new JLabel(hareket.getAciklama()));
        kart.add(bilgi, BorderLayout.CENTER);
        return kart;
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
