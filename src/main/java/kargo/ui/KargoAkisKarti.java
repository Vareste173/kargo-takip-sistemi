package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

import kargo.kargo.Kargo;
import kargo.kargo.KargoHareketi;

final class KargoAkisKarti extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color SECILI_RENK = new Color(0x2E7D32);
    private static final Color GECMIS_RENGI = new Color(0x607D8B);
    private static final DateTimeFormatter ZAMAN_BICIMI =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    KargoAkisKarti(Kargo kargo) {
        if (kargo == null) {
            throw new IllegalArgumentException("Kargo boş olamaz.");
        }

        setLayout(new BorderLayout(8, 8));
        setBackground(Color.WHITE);
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        add(baslik(kargo), BorderLayout.NORTH);
        JPanel akis = new JPanel();
        akis.setLayout(new javax.swing.BoxLayout(akis, javax.swing.BoxLayout.Y_AXIS));
        akis.setOpaque(false);
        JPanel guzergah = guzergah(kargo);
        guzergah.setAlignmentX(Component.LEFT_ALIGNMENT);
        akis.add(guzergah);
        if (kargo.teslimKoduGonderildiMi()) {
            JPanel kod = teslimKoduPaneli(kargo);
            kod.setAlignmentX(Component.LEFT_ALIGNMENT);
            akis.add(javax.swing.Box.createVerticalStrut(8));
            akis.add(kod);
        }
        JPanel hareketler = hareketAkisi(kargo.getHareketler());
        hareketler.setAlignmentX(Component.LEFT_ALIGNMENT);
        akis.add(javax.swing.Box.createVerticalStrut(8));
        akis.add(hareketler);
        add(akis, BorderLayout.CENTER);
    }

    private JPanel teslimKoduPaneli(Kargo kargo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0xE8F5E9));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xA5D6A7)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel kod = new JLabel("Teslim kodu: " + kargo.getTeslimKodu());
        kod.setFont(kod.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        kod.setForeground(SECILI_RENK);
        panel.add(kod, BorderLayout.CENTER);
        return panel;
    }

    private JPanel baslik(Kargo kargo) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JLabel takip = new JLabel(
                "Takip: " + kargo.getTakipNo() + "  |  Özellikler: "
                        + (kargo.getOzellikler().isEmpty()
                                ? "Belirtilmedi"
                                : String.join(", ", kargo.getOzellikler().stream()
                                        .map(Object::toString)
                                        .toList())));
        takip.setFont(takip.getFont().deriveFont(java.awt.Font.BOLD));
        panel.add(takip, BorderLayout.CENTER);

        JLabel durum = new JLabel(kargo.getGuncelDurum().toString());
        durum.setForeground(SECILI_RENK);
        durum.setFont(durum.getFont().deriveFont(java.awt.Font.BOLD));
        panel.add(durum, BorderLayout.EAST);
        return panel;
    }

    private JPanel guzergah(Kargo kargo) {
        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 0));
        panel.setOpaque(false);
        panel.add(adresKutusu(
                "ÇIKIŞ",
                kargo.getGonderici().getAdSoyad(),
                kargo.getGonderici().getAdres(),
                new Color(0xE3F2FD)));

        JLabel ok = new JLabel("→", SwingConstants.CENTER);
        ok.setFont(ok.getFont().deriveFont(24f));
        panel.add(ok);

        panel.add(adresKutusu(
                "TESLİMAT",
                kargo.getAlici().getAdSoyad(),
                kargo.getAlici().getTeslimAdresi(),
                new Color(0xFFF3E0)));
        return panel;
    }

    private JPanel adresKutusu(String baslik, String kisi, String adres, Color arkaPlan) {
        JPanel kutu = new JPanel(new GridLayout(0, 1, 2, 2));
        kutu.setBackground(arkaPlan);
        kutu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xCFD8DC)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        kutu.add(new JLabel(baslik));
        kutu.add(new JLabel(kisi));
        kutu.add(new JLabel(adres));
        return kutu;
    }

    private JPanel hareketAkisi(List<KargoHareketi> hareketler) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        JLabel baslik = new JLabel("Kargo aşamaları");
        baslik.setFont(baslik.getFont().deriveFont(java.awt.Font.BOLD));
        panel.add(baslik, BorderLayout.NORTH);

        JPanel adimlar = new JPanel();
        adimlar.setOpaque(false);
        adimlar.setLayout(new javax.swing.BoxLayout(adimlar, javax.swing.BoxLayout.Y_AXIS));
        for (int i = 0; i < hareketler.size(); i++) {
            boolean guncel = i == hareketler.size() - 1;
            adimlar.add(hareketKutusu(hareketler.get(i), i + 1, guncel));
            if (i < hareketler.size() - 1) {
                JLabel ok = new JLabel("↓");
                ok.setForeground(GECMIS_RENGI);
                ok.setAlignmentX(Component.LEFT_ALIGNMENT);
                ok.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 0));
                adimlar.add(ok);
            }
        }
        panel.add(adimlar, BorderLayout.CENTER);
        return panel;
    }

    private JPanel hareketKutusu(KargoHareketi hareket, int sira, boolean guncel) {
        Color renk = guncel ? SECILI_RENK : GECMIS_RENGI;
        Border cizgi = BorderFactory.createLineBorder(renk, guncel ? 2 : 1);
        JPanel kutu = new JPanel(new BorderLayout(8, 0));
        kutu.setOpaque(true);
        kutu.setBackground(guncel ? new Color(0xE8F5E9) : new Color(0xF5F7F8));
        kutu.setBorder(BorderFactory.createCompoundBorder(
                cizgi, BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        kutu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kutu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel numara = new JLabel(Integer.toString(sira), SwingConstants.CENTER);
        numara.setForeground(renk);
        numara.setFont(numara.getFont().deriveFont(java.awt.Font.BOLD));
        kutu.add(numara, BorderLayout.WEST);

        JPanel ayrintilar = new JPanel(new GridLayout(0, 1, 1, 1));
        ayrintilar.setOpaque(false);
        JLabel durum = new JLabel(hareket.getDurum().toString()
                + (guncel ? "  (GÜNCEL AŞAMA)" : ""));
        durum.setFont(durum.getFont().deriveFont(java.awt.Font.BOLD));
        ayrintilar.add(durum);
        ayrintilar.add(new JLabel(ZAMAN_BICIMI.format(hareket.getZaman())
                + "  |  " + hareket.getKonum().getSehir()
                + " / " + hareket.getKonum().getIlce()
                + " / " + hareket.getKonum().getSubeAdi()));
        ayrintilar.add(new JLabel(hareket.getAciklama()));
        kutu.add(ayrintilar, BorderLayout.CENTER);
        return kutu;
    }
}
