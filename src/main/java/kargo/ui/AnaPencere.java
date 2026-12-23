package kargo.ui;

import java.nio.file.Path;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.DosyaKargoDeposu;
import kargo.kargo.KargoDeposu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoListeleyebilir;
import kargo.kargo.KargoServisi;
import kargo.kargo.KargoYonetilebilir;
import kargo.kargo.TakipNoUretici;
import kargo.musteri.DosyaMusteriDeposu;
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
            KargoListeleyebilir kargoListeleyici,
            KargoGorevlisi gorevli) {
        super("Kargo Takip Sistemi");
        if (rol == null || takipServisi == null) {
            throw new IllegalArgumentException("Rol ve takip servisi boş olamaz.");
        }
        if (rol == Rol.GOREVLI
                && (musteriServisi == null || kargoServisi == null
                        || kargoListeleyici == null || gorevli == null)) {
            throw new IllegalArgumentException("Görevli ekranı için servisler ve görevli gerekli.");
        }

        JTabbedPane sekmeler = new JTabbedPane();
        if (gorevli instanceof DagitimGorevlisi) {
            sekmeler.addTab("Dağıtım Kargoları", new DagitimPaneli(kargoServisi, gorevli));
        } else if (rol == Rol.GOREVLI) {
            sekmeler.addTab(
                    "Müşteri İşlemleri",
                    new MusteriPaneliSwing(musteriServisi, kargoListeleyici));
            sekmeler.addTab(
                    "Kargo İşlemleri",
                    new KargoPaneli(
                            kargoServisi, kargoListeleyici, musteriServisi, gorevli));
        }
        if (!(gorevli instanceof DagitimGorevlisi)) {
            sekmeler.addTab(
                    "Kargo Takip",
                    new TakipPaneliSwing(takipServisi, rol == Rol.MUSTERI));
        }

        add(sekmeler);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AnaPencere::baslat);
    }

    private static void baslat() {
        Path veriKlasoru = Path.of(
                System.getProperty("user.home"), ".kargo-takip-sistemi");
        KargoDeposu kargoDeposu = new DosyaKargoDeposu(
                veriKlasoru.resolve("kargolar.dat"));
        TakipNoUretici uretici = new HashTakipNoUretici();
        MusteriYonetilebilir musteriServisi = new MusteriServisi(
                new DosyaMusteriDeposu(veriKlasoru.resolve("musteriler.dat")));
        KargoServisi kargoServisi = new KargoServisi(kargoDeposu, uretici);
        KargoSorgulanabilir takipServisi = new TakipServisi(kargoDeposu);

        Rol rol = rolSec();
        if (rol == null) {
            return;
        }

        KargoGorevlisi gorevli = null;
        if (rol == Rol.GOREVLI) {
            gorevli = GorevliGirisPaneli.girisYap(
                    new DosyaGorevliHesapDeposu(
                            veriKlasoru.resolve("gorevli-hesaplar.dat")));
            if (gorevli == null) {
                return;
            }
        }

        new AnaPencere(
                rol, takipServisi, musteriServisi, kargoServisi, kargoServisi, gorevli)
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

}