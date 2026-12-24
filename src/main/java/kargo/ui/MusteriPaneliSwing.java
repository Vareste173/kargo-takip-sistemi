package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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

import kargo.kargo.Kargo;
import kargo.kargo.KargoListeleyebilir;
import kargo.musteri.MusteriYonetilebilir;

/**
 * Kargo görevlisinin telefon numarasıyla müşterinin gönderi geçmişini aradığı panel.
 * İş kurallarını bilmez, yalnızca {@link MusteriYonetilebilir} arayüzünü kullanır.
 */
public class MusteriPaneliSwing extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color HATA_RENGI = new Color(0xC62828);

    private final transient MusteriYonetilebilir yonetim;
    private final transient KargoGecmisiGosterici kargoGecmisi;
    private final JLabel durumEtiketi = new JLabel(" ");

    public MusteriPaneliSwing(
            MusteriYonetilebilir yonetim,
            KargoListeleyebilir kargoListeleyici) {
        if (yonetim == null || kargoListeleyici == null) {
            throw new IllegalArgumentException(
                    "Müşteri ve kargo listeleme servisleri boş olamaz.");
        }
        this.yonetim = yonetim;
        this.kargoGecmisi = new KargoGecmisiGosterici(kargoListeleyici);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(aramaPaneli(), BorderLayout.NORTH);
        JPanel sonuc = new JPanel();
        sonuc.setLayout(new BoxLayout(sonuc, BoxLayout.Y_AXIS));
        sonuc.setBorder(BorderFactory.createEmptyBorder(12, 4, 12, 4));
        JScrollPane kaydirma = new JScrollPane(sonuc);
        kaydirma.setBorder(BorderFactory.createLineBorder(new Color(0xCFD8DC)));
        add(kaydirma, BorderLayout.CENTER);
        this.sonuc = sonuc;
        add(durumEtiketi, BorderLayout.SOUTH);
    }

    private final JPanel sonuc;

    private JPanel aramaPaneli() {
        JPanel panel = new JPanel(new BorderLayout(8, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
        JPanel baslikAlani = new JPanel(new BorderLayout(0, 4));
        JLabel baslik = new JLabel("Müşteri Kargo Geçmişi", SwingConstants.CENTER);
        baslik.setFont(baslik.getFont().deriveFont(Font.BOLD, 20f));
        JLabel altBaslik = new JLabel(
                "Telefon numarasıyla gönderilen ve alınan kargoları görüntüleyin.",
                SwingConstants.CENTER);
        altBaslik.setForeground(new Color(0x546E7A));
        baslikAlani.add(baslik, BorderLayout.NORTH);
        baslikAlani.add(altBaslik, BorderLayout.SOUTH);
        panel.add(baslikAlani, BorderLayout.NORTH);

        JPanel ust = new JPanel(new GridBagLayout());
        ust.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        ust.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        ust.add(new JLabel("Telefon numarası"), c);
        JTextField telefon = new JTextField(22);
        telefon.setToolTipText("Gönderici veya alıcı olarak kullanılan telefon numarası");
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        ust.add(telefon, c);

        JButton ara = new JButton("Ara");
        ara.setBackground(new Color(0xE3F2FD));
        ara.addActionListener(e -> {
            musteriKargolariniAra(telefon.getText());
        });
        telefon.addActionListener(e -> musteriKargolariniAra(telefon.getText()));
        c.gridx = 2;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        ust.add(ara, c);

        panel.add(ust, BorderLayout.CENTER);
        return panel;
    }

    private void musteriKargolariniAra(String girilenTelefon) {
        String telefon = girilenTelefon == null ? "" : girilenTelefon.trim();
        sonuc.removeAll();
        if (telefon.isEmpty()) {
            sonuc.revalidate();
            sonuc.repaint();
            hata("Lütfen müşteri telefon numarasını girin.");
            return;
        }

        List<Kargo> gonderdikleri = kargoGecmisi.gondericiKargolari(telefon);
        List<Kargo> aldiklari = kargoGecmisi.aliciKargolari(telefon);
        if (gonderdikleri.isEmpty() && aldiklari.isEmpty()) {
            boolean kayitli = yonetim.gondericiBul(telefon).isPresent()
                    || yonetim.aliciBul(telefon).isPresent();
            if (kayitli) {
                kategorileriGoster(telefon, gonderdikleri, aldiklari);
                durumEtiketi.setText(" ");
            } else {
                JLabel mesaj = new JLabel(
                        "Bu telefon numarasıyla ilişkili müşteri veya kargo kaydı bulunamadı.");
                mesaj.setAlignmentX(LEFT_ALIGNMENT);
                sonuc.add(mesaj);
                hata("Kayıt bulunamadı.");
            }
        } else {
            kategorileriGoster(telefon, gonderdikleri, aldiklari);
            durumEtiketi.setText(" ");
        }
        sonuc.revalidate();
        sonuc.repaint();
    }

    private void kategorileriGoster(
            String telefon,
            List<Kargo> gonderdikleri,
            List<Kargo> aldiklari) {
        JButton gonderdikleriButonu = gezinmeButonu(
                "Gönderdiği kargolar (" + gonderdikleri.size() + ")");
        gonderdikleriButonu.addActionListener(event -> kargoListesiniGoster(
                telefon, "Gönderdiği kargolar", gonderdikleri));
        sonuc.add(gonderdikleriButonu);
        sonuc.add(Box.createVerticalStrut(10));

        JButton aldiklariButonu = gezinmeButonu(
                "Aldığı kargolar (" + aldiklari.size() + ")");
        aldiklariButonu.addActionListener(event -> kargoListesiniGoster(
                telefon, "Aldığı kargolar", aldiklari));
        sonuc.add(aldiklariButonu);
    }

    private void kargoListesiniGoster(
            String telefon,
            String grupBasligi,
            List<Kargo> kargolar) {
        sonuc.removeAll();
        JButton geri = gezinmeButonu("← Müşteri kargo geçmişine dön");
        geri.addActionListener(event -> musteriKargolariniAra(telefon));
        sonuc.add(geri);
        sonuc.add(Box.createVerticalStrut(12));

        JLabel baslik = new JLabel(grupBasligi + " (" + kargolar.size() + ")");
        baslik.setFont(baslik.getFont().deriveFont(Font.BOLD, 18f));
        baslik.setAlignmentX(LEFT_ALIGNMENT);
        sonuc.add(baslik);
        sonuc.add(Box.createVerticalStrut(8));

        for (Kargo kargo : kargolar) {
            String satirMetni = "<html><b>Takip kodu: " + kargo.getTakipNo()
                    + "</b><br>" + kargo.getGonderici().getAdSoyad()
                    + " &nbsp;→&nbsp; " + kargo.getAlici().getAdSoyad() + "</html>";
            JButton kargoButonu = gezinmeButonu(satirMetni);
            kargoButonu.addActionListener(event ->
                    kargoDetayiniGoster(telefon, grupBasligi, kargolar, kargo));
            sonuc.add(kargoButonu);
            sonuc.add(Box.createVerticalStrut(8));
        }
        sonuc.revalidate();
        sonuc.repaint();
    }

    private void kargoDetayiniGoster(
            String telefon,
            String grupBasligi,
            List<Kargo> kargolar,
            Kargo kargo) {
        sonuc.removeAll();
        JButton geri = gezinmeButonu("← " + grupBasligi + " listesine dön");
        geri.addActionListener(event -> kargoListesiniGoster(
                telefon, grupBasligi, kargolar));
        sonuc.add(geri);
        sonuc.add(Box.createVerticalStrut(12));
        KargoAkisKarti kart = new KargoAkisKarti(kargo);
        kart.setAlignmentX(LEFT_ALIGNMENT);
        sonuc.add(kart);
        sonuc.revalidate();
        sonuc.repaint();
    }

    private JButton gezinmeButonu(String metin) {
        JButton buton = new JButton(metin);
        buton.setHorizontalAlignment(SwingConstants.LEFT);
        buton.setBackground(Color.WHITE);
        buton.setFocusPainted(false);
        buton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        buton.setAlignmentX(LEFT_ALIGNMENT);
        buton.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 72));
        return buton;
    }

    private void hata(String mesaj) {
        durumEtiketi.setForeground(HATA_RENGI);
        durumEtiketi.setText("Hata: " + mesaj);
    }
}