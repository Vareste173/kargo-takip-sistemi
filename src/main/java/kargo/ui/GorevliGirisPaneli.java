package kargo.ui;

import java.awt.GridLayout;
import java.util.Optional;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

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
                    return kaydedilen;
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
        JTextField subeAdi = new JTextField(18);
        JComboBox<GorevliTuru> tur = new JComboBox<>(GorevliTuru.values());
        JPanel form = form(adSoyad, subeAdi, tur);

        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(
                    null, form, "Görevli Kayıt", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (sonuc != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                String adSoyadDegeri = adSoyad.getText();
                String subeDegeri = subeAdi.getText();
                GorevliTuru turDegeri = (GorevliTuru) tur.getSelectedItem();
                Optional<GorevliHesabi> mevcut = hesapDeposu.bul(adSoyadDegeri, subeDegeri);
                if (mevcut.isPresent()) {
                    throw new IllegalArgumentException(
                            "Bu ad soyad ve şube ile kayıtlı hesap zaten var.");
                }
                String sicilNo = "HESAP-" + Math.abs(
                        (adSoyadDegeri.trim() + "|" + subeDegeri.trim()).hashCode());
                GorevliHesabi hesap = new GorevliHesabi(
                        adSoyadDegeri, subeDegeri, turDegeri, sicilNo);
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
        JTextField subeAdi = new JTextField(18);
        JPanel form = form(adSoyad, subeAdi, null);
        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(
                    null, form, "Görevli Giriş", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (sonuc != JOptionPane.OK_OPTION) {
                return null;
            }
            Optional<GorevliHesabi> hesap = hesapDeposu.bul(
                    adSoyad.getText(), subeAdi.getText());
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
            JTextField subeAdi,
            JComboBox<GorevliTuru> tur) {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Ad soyad:"));
        form.add(adSoyad);
        form.add(new JLabel("Şube adı:"));
        form.add(subeAdi);
        if (tur != null) {
            form.add(new JLabel("Görevli türü:"));
            form.add(tur);
        }
        return form;
    }

    private static KargoGorevlisi gorevliOlustur(GorevliHesabi hesap) {
        Konum sube = new Konum("Belirtilmedi", "Belirtilmedi", hesap.getSubeAdi());
        if (hesap.getTur() == GorevliTuru.DAGITIM_GOREVLISI) {
            return new DagitimGorevlisi(
                    hesap.getAdSoyad(), "0000000000", hesap.getSicilNo(), sube);
        }
        return new SubeGorevlisi(
                hesap.getAdSoyad(), "0000000000", hesap.getSicilNo(), sube);
    }
}
