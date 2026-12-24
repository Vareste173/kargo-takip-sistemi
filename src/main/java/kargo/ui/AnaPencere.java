package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Path;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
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
        this(
                rol,
                takipServisi,
                musteriServisi,
                kargoServisi,
                kargoListeleyici,
                gorevli,
                null);
    }

    public AnaPencere(
            Rol rol,
            KargoSorgulanabilir takipServisi,
            MusteriYonetilebilir musteriServisi,
            KargoYonetilebilir kargoServisi,
            KargoListeleyebilir kargoListeleyici,
            KargoGorevlisi gorevli,
            GorevliHesapDeposu gorevliHesapDeposu) {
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
        sekmeler.setFont(sekmeler.getFont().deriveFont(Font.BOLD, 13f));
        if (gorevli instanceof DagitimGorevlisi) {
            sekmeler.addTab("Dağıtım Kargoları", new DagitimPaneli(kargoServisi, gorevli));
        } else if (rol == Rol.GOREVLI) {
            sekmeler.addTab(
                    "Müşteri İşlemleri",
                    new MusteriPaneliSwing(musteriServisi, kargoListeleyici));
            sekmeler.addTab(
                    "Kargo İşlemleri",
                    new KargoPaneli(
                            kargoServisi,
                            kargoListeleyici,
                            musteriServisi,
                            gorevli,
                            gorevliHesapDeposu));
        }
        if (!(gorevli instanceof DagitimGorevlisi)) {
            sekmeler.addTab(
                    "Kargo Takip",
                    new TakipPaneliSwing(takipServisi, rol == Rol.MUSTERI));
        }

        add(sekmeler);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(760, 560));
        setSize(900, 680);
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
        GorevliHesapDeposu gorevliHesapDeposu = null;
        if (rol == Rol.GOREVLI) {
            gorevliHesapDeposu = VarsayilanGorevliler.kaliciDepoyuHazirla(
                    veriKlasoru.resolve("gorevli-hesaplar.dat"));
            gorevli = GorevliGirisPaneli.girisYap(gorevliHesapDeposu);
            if (gorevli == null) {
                return;
            }
        }

        new AnaPencere(
                rol,
                takipServisi,
                musteriServisi,
                kargoServisi,
                kargoServisi,
                gorevli,
                gorevliHesapDeposu)
                .setVisible(true);
    }

    /** Müşteri / Görevli seçimi. Pencere kapatılırsa null döner. */
    private static Rol rolSec() {
        JPanel secimPaneli = new JPanel(new BorderLayout(0, 18));
        secimPaneli.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));

        JPanel baslik = new JPanel(new GridLayout(0, 1, 0, 6));
        baslik.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        baslik.setBackground(new Color(0xE8F1FA));
        JLabel baslikEtiketi = new JLabel("Kargo Takip Sistemi");
        baslikEtiketi.setHorizontalAlignment(JLabel.CENTER);
        baslikEtiketi.setFont(baslikEtiketi.getFont().deriveFont(Font.BOLD, 22f));
        JLabel altBaslik = new JLabel("Devam etmek için kullanıcı türünüzü seçin.");
        altBaslik.setHorizontalAlignment(JLabel.CENTER);
        baslik.add(baslikEtiketi);
        baslik.add(altBaslik);
        secimPaneli.add(baslik, BorderLayout.NORTH);

        JRadioButton musteri = rolSecimKarti("Müşteri", "Kargo takibi ve gönderi bilgileri");
        JRadioButton gorevli = rolSecimKarti("Görevli", "Şube ve dağıtım işlemleri");
        ButtonGroup roller = new ButtonGroup();
        roller.add(musteri);
        roller.add(gorevli);
        musteri.setSelected(true);
        JPanel secenekler = new JPanel(new GridLayout(1, 2, 12, 0));
        secenekler.add(musteri);
        secenekler.add(gorevli);
        secimPaneli.add(secenekler, BorderLayout.CENTER);

        int sonuc = JOptionPane.showConfirmDialog(
                null,
                secimPaneli,
                "Kargo Takip Sistemi",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) {
            return null;
        }
        return gorevli.isSelected() ? Rol.GOREVLI : Rol.MUSTERI;
    }

    private static JRadioButton rolSecimKarti(String baslik, String aciklama) {
        JRadioButton secim = new JRadioButton(
                "<html><div style='text-align:center'><b style='font-size:15px'>"
                        + baslik + "</b><br><br>" + aciklama + "</div></html>");
        secim.setHorizontalAlignment(JRadioButton.CENTER);
        secim.setVerticalTextPosition(JRadioButton.BOTTOM);
        secim.setHorizontalTextPosition(JRadioButton.CENTER);
        secim.setPreferredSize(new java.awt.Dimension(220, 100));
        secim.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xB0BEC5)),
                BorderFactory.createEmptyBorder(14, 12, 14, 12)));
        secim.setBackground(Color.WHITE);
        secim.setOpaque(true);
        return secim;
    }

}