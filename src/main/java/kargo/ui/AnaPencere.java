package kargo.ui;

import java.awt.GridLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import kargo.kargo.BellekKargoDeposu;
import kargo.kargo.KargoDeposu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoServisi;
import kargo.kargo.SubeGorevlisi;
import kargo.kargo.KargoYonetilebilir;
import kargo.kargo.Konum;
import kargo.kargo.TakipNoUretici;
import kargo.musteri.BellekMusteriDeposu;
import kargo.musteri.MusteriServisi;
import kargo.musteri.MusteriYonetilebilir;
import kargo.takip.HashTakipNoUretici;
import kargo.takip.KargoSorgulanabilir;
import kargo.takip.TakipServisi;

/**
 * Uygulamanın ana penceresi. Seçilen role göre sekmeleri gösterir.
 * Somut sınıflar (servisler, depolar) yalnızca {@link #main(String[])} içinde
 * kurucuyla birbirine bağlanır, pencerenin kendisi yalnızca arayüzleri bilir.
 */
public class AnaPencere extends JFrame {

    private static final long serialVersionUID = 1L;

    public AnaPencere(
            Rol rol,
            KargoSorgulanabilir takipServisi,
            MusteriYonetilebilir musteriServisi,
            KargoYonetilebilir kargoServisi,
            KargoGorevlisi gorevli) {
        super("Kargo Takip Sistemi");
        if (rol == null || takipServisi == null) {
            throw new IllegalArgumentException("Rol ve takip servisi boş olamaz.");
        }
        if (rol == Rol.GOREVLI
                && (musteriServisi == null || kargoServisi == null || gorevli == null)) {
            throw new IllegalArgumentException("Görevli ekranı için servisler ve görevli gerekli.");
        }

        JTabbedPane sekmeler = new JTabbedPane();
        if (rol == Rol.GOREVLI) {
            sekmeler.addTab("Müşteri İşlemleri", new MusteriPaneliSwing(musteriServisi));
            sekmeler.addTab("Kargo İşlemleri", new KargoPaneli(kargoServisi, musteriServisi, gorevli));
        }
        sekmeler.addTab("Kargo Takip", new TakipPaneliSwing(takipServisi));

        add(sekmeler);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AnaPencere::baslat);
    }

    private static void baslat() {
        KargoDeposu kargoDeposu = new BellekKargoDeposu();
        TakipNoUretici uretici = new HashTakipNoUretici();
        MusteriYonetilebilir musteriServisi = new MusteriServisi(new BellekMusteriDeposu());
        KargoYonetilebilir kargoServisi = new KargoServisi(kargoDeposu, uretici);
        KargoSorgulanabilir takipServisi = new TakipServisi(kargoDeposu);

        Rol rol = rolSec();
        if (rol == null) {
            return;
        }

        KargoGorevlisi gorevli = null;
        if (rol == Rol.GOREVLI) {
            gorevli = gorevliBilgisiAl();
            if (gorevli == null) {
                return;
            }
        }

        new AnaPencere(rol, takipServisi, musteriServisi, kargoServisi, gorevli)
                .setVisible(true);
    }

    /** Müşteri / Görevli seçimi. Pencere kapatılırsa null döner. */
    private static Rol rolSec() {
        Object[] secenekler = {"Müşteri", "Görevli"};
        int secim = JOptionPane.showOptionDialog(
                null,
                "Lütfen rolünüzü seçin:",
                "Kargo Takip Sistemi",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                secenekler,
                secenekler[0]);
        if (secim == 0) {
            return Rol.MUSTERI;
        }
        if (secim == 1) {
            return Rol.GOREVLI;
        }
        return null;
    }

    /** Görevli bilgilerini form diyaloğundan alır. İptal edilirse null döner. */
    private static KargoGorevlisi gorevliBilgisiAl() {
        JTextField adSoyad = new JTextField(15);
        JTextField telefon = new JTextField(15);
        JTextField sicilNo = new JTextField(15);
        JTextField sehir = new JTextField(15);
        JTextField ilce = new JTextField(15);
        JTextField subeAdi = new JTextField(15);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Ad soyad:"));
        form.add(adSoyad);
        form.add(new JLabel("Telefon:"));
        form.add(telefon);
        form.add(new JLabel("Sicil no:"));
        form.add(sicilNo);
        form.add(new JLabel("Şehir:"));
        form.add(sehir);
        form.add(new JLabel("İlçe:"));
        form.add(ilce);
        form.add(new JLabel("Şube adı:"));
        form.add(subeAdi);

        while (true) {
            int sonuc = JOptionPane.showConfirmDialog(
                    null,
                    form,
                    "Görevli Bilgileri",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (sonuc != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return new SubeGorevlisi(
                        adSoyad.getText(),
                        telefon.getText(),
                        sicilNo.getText(),
                        new Konum(sehir.getText(), ilce.getText(), subeAdi.getText()));
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(),
                        "Hata",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
