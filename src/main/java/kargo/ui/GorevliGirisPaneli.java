package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Optional;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.Konum;
import kargo.kargo.SubeGorevlisi;

public final class GorevliGirisPaneli {

    private GorevliGirisPaneli() {
    }

    public static KargoGorevlisi girisYap(GorevliHesapDeposu hesapDeposu) {
        if (hesapDeposu == null) {
            throw new IllegalArgumentException("Hesap deposu boş olamaz.");
        }
        while (true) {
            Object[] secenekler = {"Kayıt Ol", "Giriş Yap", "İptal"};
            int secim = JOptionPane.showOptionDialog(
                    null,
                    "Görevli hesabı seçin:",
                    "Görevli Girişi",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    secenekler,
                    secenekler[0]);
            if (secim == 2 || secim == JOptionPane.CLOSED_OPTION) {
                return null;
            }
            if (secim == 0) {
                KargoGorevlisi kaydedilen = kayitOl(hesapDeposu);
                if (kaydedilen != null) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Görevli hesabı kaydedildi. Başka görevli ekleyebilir "
                                    + "veya giriş yapabilirsiniz.",
                            "Kayıt tamamlandı",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                KargoGorevlisi giris = giris(hesapDeposu);
                if (giris != null) {
                    return giris;
                }
            }
        }
    }

    private static KargoGorevlisi kayitOl(GorevliHesapDeposu hesapDeposu) {
        JTextField adSoyad = new JTextField(18);
        JComboBox<String> sehir = sehirSecimi();
        JComboBox<String> subeAdi = subeSecimi(sehir);
        JComboBox<GorevliTuru> tur = new JComboBox<>(GorevliTuru.values());
        JPanel form = form(adSoyad, sehir, subeAdi, tur);

        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(
                    null, form, "Görevli Kayıt", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (sonuc != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                String adSoyadDegeri = adSoyad.getText();
                String sehirDegeri = (String) sehir.getSelectedItem();
                String subeDegeri = (String) subeAdi.getSelectedItem();
                GorevliTuru turDegeri = (GorevliTuru) tur.getSelectedItem();
                Optional<GorevliHesabi> mevcut = hesapDeposu.bul(
                        adSoyadDegeri, sehirDegeri, subeDegeri);
                if (mevcut.isPresent()) {
                    throw new IllegalArgumentException(
                            "Bu ad soyad ve şube ile kayıtlı hesap zaten var.");
                }
                String ilce = TurkiyeSubeleri.ilceyiGetir(sehirDegeri, subeDegeri);
                String sicilNo = "HESAP-" + UUID.randomUUID();
                GorevliHesabi hesap = new GorevliHesabi(
                        adSoyadDegeri, sehirDegeri, ilce, subeDegeri, turDegeri, sicilNo);
                hesapDeposu.kaydet(hesap);
                return gorevliOlustur(hesap);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        null, e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static KargoGorevlisi giris(GorevliHesapDeposu hesapDeposu) {
        JTextField adSoyad = new JTextField(18);
        JComboBox<String> sehir = sehirSecimi();
        JComboBox<String> subeAdi = subeSecimi(sehir);
        JPanel form = form(adSoyad, sehir, subeAdi, null);
        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(
                    null, form, "Görevli Giriş", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (sonuc != JOptionPane.OK_OPTION) {
                return null;
            }
            Optional<GorevliHesabi> hesap = hesapDeposu.bul(
                    adSoyad.getText(),
                    (String) sehir.getSelectedItem(),
                    (String) subeAdi.getSelectedItem());
            if (hesap.isPresent()) {
                return gorevliOlustur(hesap.get());
            }
            JOptionPane.showMessageDialog(
                    null,
                    "Ad soyad veya şube bulunamadı.",
                    "Hata",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JPanel form(
            JTextField adSoyad,
            JComboBox<String> sehir,
            JComboBox<String> subeAdi,
            JComboBox<GorevliTuru> tur) {
        JPanel form = new JPanel(new BorderLayout(0, 14));
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JLabel baslik = new JLabel(
                tur == null ? "Görevli hesabınıza giriş yapın" : "Yeni görevli hesabı oluşturun",
                SwingConstants.LEFT);
        baslik.setFont(baslik.getFont().deriveFont(Font.BOLD, 17f));
        JPanel ust = new JPanel(new GridLayout(0, 1, 0, 5));
        ust.setBackground(new Color(0xE8F1FA));
        ust.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        ust.add(baslik);
        ust.add(new JLabel("İlçenize karşılık gelen şubeyi seçin."));
        form.add(ust, BorderLayout.NORTH);

        JPanel alanlar = new JPanel(new GridLayout(0, 2, 10, 10));
        alanlar.setBorder(BorderFactory.createEmptyBorder(8, 2, 2, 2));
        alanlar.add(new JLabel("Ad soyad:"));
        alanlar.add(adSoyad);
        alanlar.add(new JLabel("İl:"));
        alanlar.add(sehir);
        alanlar.add(new JLabel("İlçe / şube:"));
        alanlar.add(subeAdi);
        if (tur != null) {
            alanlar.add(new JLabel("Görevli türü:"));
            alanlar.add(tur);
        }
        form.add(alanlar, BorderLayout.CENTER);
        return form;
    }

    private static JComboBox<String> sehirSecimi() {
        return new JComboBox<>(TurkiyeSubeleri.sehirleriGetir().toArray(String[]::new));
    }

    private static JComboBox<String> subeSecimi(JComboBox<String> sehir) {
        JComboBox<String> sube = new JComboBox<>();
        Runnable yenile = () -> {
            String secilenSehir = (String) sehir.getSelectedItem();
            sube.removeAllItems();
            for (String subeAdi : TurkiyeSubeleri.subeleriGetir(secilenSehir)) {
                sube.addItem(subeAdi);
            }
        };
        sehir.addActionListener(event -> yenile.run());
        yenile.run();
        return sube;
    }

    static KargoGorevlisi gorevliOlustur(GorevliHesabi hesap) {
        Konum sube = new Konum(hesap.getSehir(), hesap.getIlce(), hesap.getSubeAdi());
        if (hesap.getTur() == GorevliTuru.DAGITIM_GOREVLISI) {
            return new DagitimGorevlisi(
                    hesap.getAdSoyad(), "0000000000", hesap.getSicilNo(), sube);
        }
        return new SubeGorevlisi(
                hesap.getAdSoyad(), "0000000000", hesap.getSicilNo(), sube);
    }
}
