package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import kargo.kargo.Kargo;
import kargo.kargo.KargoListeleyebilir;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriYonetilebilir;

/**
 * Kargo görevlisinin gönderici veya alıcı kaydı aradığı pencere paneli.
 * İş kurallarını bilmez, yalnızca {@link MusteriYonetilebilir} arayüzünü kullanır.
 */
public class MusteriPaneliSwing extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color BASARI_RENGI = new Color(0x2E7D32);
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

        add(aramaPaneli(), BorderLayout.CENTER);
        add(durumEtiketi, BorderLayout.SOUTH);
    }

    private JPanel aramaPaneli() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel ust = new JPanel(new GridBagLayout());
        JComboBox<String> tur = new JComboBox<>(new String[] {"Gönderici", "Alıcı"});
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridx = 0;
        c.gridy = 0;
        ust.add(new JLabel("Kayıt türü"), c);
        c.gridx = 1;
        ust.add(tur, c);
        JTextField telefon = alanEkle(ust, "Telefon", 1);

        JPanel sonuc = new JPanel();
        sonuc.setLayout(new javax.swing.BoxLayout(sonuc, javax.swing.BoxLayout.Y_AXIS));
        sonuc.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        JTextArea kisiBilgisi = new JTextArea(3, 30);
        kisiBilgisi.setEditable(false);
        kisiBilgisi.setLineWrap(true);
        kisiBilgisi.setWrapStyleWord(true);
        kisiBilgisi.setAlignmentX(LEFT_ALIGNMENT);
        JPanel kargoAkislari = new JPanel();
        kargoAkislari.setLayout(
                new javax.swing.BoxLayout(kargoAkislari, javax.swing.BoxLayout.Y_AXIS));
        kargoAkislari.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        kargoAkislari.setAlignmentX(LEFT_ALIGNMENT);
        sonuc.add(kisiBilgisi);
        sonuc.add(new JLabel("Kargo hareket akışları"));
        sonuc.add(kargoAkislari);

        JButton ara = new JButton("Ara");
        ara.addActionListener(e -> {
            if ("Gönderici".equals(tur.getSelectedItem())) {
                Optional<Gonderici> bulunan = yonetim.gondericiBul(telefon.getText());
                if (bulunan.isPresent()) {
                    Gonderici g = bulunan.get();
                    kisiBilgisi.setText("Ad soyad : " + g.getAdSoyad()
                            + "\nTelefon  : " + g.getTelefon()
                            + "\nAdres    : " + g.getAdres());
                    kargoAkislariniGoster(
                            kargoAkislari, kargoGecmisi.gondericiKargolari(g.getTelefon()));
                    basari("Gönderici bulundu.");
                } else {
                    kisiBilgisi.setText("");
                    kargoAkislariniGoster(kargoAkislari, List.of());
                    hata("Bu telefon numarasıyla kayıtlı gönderici bulunamadı.");
                }
            } else {
                Optional<Alici> bulunan = yonetim.aliciBul(telefon.getText());
                if (bulunan.isPresent()) {
                    Alici a = bulunan.get();
                    kisiBilgisi.setText("Ad soyad      : " + a.getAdSoyad()
                            + "\nTelefon       : " + a.getTelefon()
                            + "\nTeslim adresi : " + a.getTeslimAdresi());
                    kargoAkislariniGoster(
                            kargoAkislari, kargoGecmisi.aliciKargolari(a.getTelefon()));
                    basari("Alıcı bulundu.");
                } else {
                    kisiBilgisi.setText("");
                    kargoAkislariniGoster(kargoAkislari, List.of());
                    hata("Bu telefon numarasıyla kayıtlı alıcı bulunamadı.");
                }
            }
        });
        butonEkle(ust, ara, 2);

        panel.add(ust, BorderLayout.NORTH);
        panel.add(new JScrollPane(sonuc), BorderLayout.CENTER);
        return panel;
    }

    private void kargoAkislariniGoster(JPanel hedef, List<Kargo> kargolar) {
        hedef.removeAll();
        if (kargolar.isEmpty()) {
            JLabel bosMesaj = new JLabel("Bu kişiyle ilişkili kargo kaydı bulunamadı.");
            bosMesaj.setAlignmentX(LEFT_ALIGNMENT);
            hedef.add(bosMesaj);
        } else {
            for (Kargo kargo : kargolar) {
                hedef.add(new KargoAkisKarti(kargo));
                hedef.add(javax.swing.Box.createVerticalStrut(8));
            }
        }
        hedef.revalidate();
        hedef.repaint();
    }

    private JTextField alanEkle(JPanel form, String etiket, int satir) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.gridy = satir;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(etiket), c);

        JTextField alan = new JTextField(20);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        form.add(alan, c);
        return alan;
    }

    private void butonEkle(JPanel form, JButton buton, int satir) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 4, 4, 4);
        c.gridx = 1;
        c.gridy = satir;
        c.anchor = GridBagConstraints.WEST;
        form.add(buton, c);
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