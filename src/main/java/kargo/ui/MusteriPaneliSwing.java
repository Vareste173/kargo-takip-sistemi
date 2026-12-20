package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriYonetilebilir;

/**
 * Kargo görevlisinin gönderici ve alıcı eklediği, aradığı pencere paneli.
 * İş kurallarını bilmez, yalnızca {@link MusteriYonetilebilir} arayüzünü kullanır.
 */
public class MusteriPaneliSwing extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color BASARI_RENGI = new Color(0x2E7D32);
    private static final Color HATA_RENGI = new Color(0xC62828);

    private final transient MusteriYonetilebilir yonetim;
    private final JLabel durumEtiketi = new JLabel(" ");

    public MusteriPaneliSwing(MusteriYonetilebilir yonetim) {
        if (yonetim == null) {
            throw new IllegalArgumentException("Müşteri servisi boş olamaz.");
        }
        this.yonetim = yonetim;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Gönderici Ekle", gondericiEklePaneli());
        sekmeler.addTab("Alıcı Ekle", aliciEklePaneli());
        sekmeler.addTab("Kayıt Ara", aramaPaneli());

        add(sekmeler, BorderLayout.CENTER);
        add(durumEtiketi, BorderLayout.SOUTH);
    }

    private JPanel gondericiEklePaneli() {
        JPanel form = new JPanel(new GridBagLayout());
        JTextField adSoyad = alanEkle(form, "Ad soyad", 0);
        JTextField telefon = alanEkle(form, "Telefon", 1);
        JTextField adres = alanEkle(form, "Adres", 2);

        JButton ekle = new JButton("Gönderici Ekle");
        ekle.addActionListener(e -> {
            try {
                Gonderici g = yonetim.gondericiEkle(adSoyad.getText(), telefon.getText(), adres.getText());
                basari("Gönderici eklendi: " + g.getAdSoyad() + " (" + g.getTelefon() + ")");
                temizle(adSoyad, telefon, adres);
            } catch (IllegalArgumentException ex) {
                hata(ex.getMessage());
            }
        });
        butonEkle(form, ekle, 3);
        return form;
    }

    private JPanel aliciEklePaneli() {
        JPanel form = new JPanel(new GridBagLayout());
        JTextField adSoyad = alanEkle(form, "Ad soyad", 0);
        JTextField telefon = alanEkle(form, "Telefon", 1);
        JTextField teslimAdresi = alanEkle(form, "Teslim adresi", 2);

        JButton ekle = new JButton("Alıcı Ekle");
        ekle.addActionListener(e -> {
            try {
                Alici a = yonetim.aliciEkle(adSoyad.getText(), telefon.getText(), teslimAdresi.getText());
                basari("Alıcı eklendi: " + a.getAdSoyad() + " (" + a.getTelefon() + ")");
                temizle(adSoyad, telefon, teslimAdresi);
            } catch (IllegalArgumentException ex) {
                hata(ex.getMessage());
            }
        });
        butonEkle(form, ekle, 3);
        return form;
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

        JTextArea sonuc = new JTextArea(5, 30);
        sonuc.setEditable(false);

        JButton ara = new JButton("Ara");
        ara.addActionListener(e -> {
            if ("Gönderici".equals(tur.getSelectedItem())) {
                Optional<Gonderici> bulunan = yonetim.gondericiBul(telefon.getText());
                if (bulunan.isPresent()) {
                    Gonderici g = bulunan.get();
                    sonuc.setText("Ad soyad : " + g.getAdSoyad() + "\nTelefon  : " + g.getTelefon()
                            + "\nAdres    : " + g.getAdres());
                    basari("Gönderici bulundu.");
                } else {
                    sonuc.setText("");
                    hata("Bu telefon numarasıyla kayıtlı gönderici bulunamadı.");
                }
            } else {
                Optional<Alici> bulunan = yonetim.aliciBul(telefon.getText());
                if (bulunan.isPresent()) {
                    Alici a = bulunan.get();
                    sonuc.setText("Ad soyad      : " + a.getAdSoyad() + "\nTelefon       : " + a.getTelefon()
                            + "\nTeslim adresi : " + a.getTeslimAdresi());
                    basari("Alıcı bulundu.");
                } else {
                    sonuc.setText("");
                    hata("Bu telefon numarasıyla kayıtlı alıcı bulunamadı.");
                }
            }
        });
        butonEkle(ust, ara, 2);

        panel.add(ust, BorderLayout.NORTH);
        panel.add(new JScrollPane(sonuc), BorderLayout.CENTER);
        return panel;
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

    private void temizle(JTextField... alanlar) {
        for (JTextField alan : alanlar) {
            alan.setText("");
        }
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