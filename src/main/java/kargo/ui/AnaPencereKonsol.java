package kargo.ui;

import java.nio.file.Path;
import java.util.Scanner;

import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.DosyaKargoDeposu;
import kargo.kargo.KargoDeposu;
import kargo.kargo.KargoGorevlisi;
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
 * Konsol sürümünün ana sınıfı. Somut sınıfları yalnızca burada oluşturur ve
 * arayüz olarak konsol panellerine verir (bileşim kökü).
 */
public class AnaPencereKonsol {

    private final Scanner scanner;
    private final Rol rol;
    private final MusteriPaneli musteriPaneli;
    private final KargoPaneliTerminal kargoPaneli;
    private final DagitimPaneliTerminal dagitimPaneli;
    private final TakipPaneli takipPaneli;

    public AnaPencereKonsol(
            Scanner scanner,
            Rol rol,
            KargoSorgulanabilir takipServisi,
            MusteriYonetilebilir musteriServisi,
            KargoYonetilebilir kargoServisi,
            KargoGorevlisi gorevli) {
        this(
                scanner,
                rol,
                takipServisi,
                musteriServisi,
                kargoServisi,
                gorevli,
                null);
    }

    public AnaPencereKonsol(
            Scanner scanner,
            Rol rol,
            KargoSorgulanabilir takipServisi,
            MusteriYonetilebilir musteriServisi,
            KargoYonetilebilir kargoServisi,
            KargoGorevlisi gorevli,
            GorevliHesapDeposu gorevliHesapDeposu) {
        if (scanner == null || rol == null || takipServisi == null) {
            throw new IllegalArgumentException("Okuyucu, rol ve takip servisi boş olamaz.");
        }
        if (rol == Rol.GOREVLI
                && (musteriServisi == null || kargoServisi == null || gorevli == null)) {
            throw new IllegalArgumentException("Görevli ekranı için servisler ve görevli gerekli.");
        }
        this.scanner = scanner;
        this.rol = rol;
        this.takipPaneli = new TakipPaneli(
                scanner, takipServisi, rol == Rol.MUSTERI);
        if (gorevli instanceof DagitimGorevlisi) {
            this.musteriPaneli = null;
            this.kargoPaneli = null;
            this.dagitimPaneli = new DagitimPaneliTerminal(
                    scanner, kargoServisi, gorevli);
        } else if (rol == Rol.GOREVLI) {
            this.musteriPaneli = new MusteriPaneli(scanner, musteriServisi);
            this.kargoPaneli = new KargoPaneliTerminal(
                    scanner, kargoServisi, musteriServisi, gorevli, gorevliHesapDeposu);
            this.dagitimPaneli = null;
        } else {
            this.musteriPaneli = null;
            this.kargoPaneli = null;
            this.dagitimPaneli = null;
        }
    }

    public void calistir() {
        while (true) {
            System.out.println("=== Kargo Takip Sistemi ===");
            if (dagitimPaneli != null) {
                System.out.println("1. Dağıtım kargoları");
            } else if (rol == Rol.GOREVLI) {
                System.out.println("1. Müşteri işlemleri");
                System.out.println("2. Kargo işlemleri");
            }
            if (dagitimPaneli == null) {
                System.out.println("3. Kargo takip");
            }
            System.out.println("0. Çıkış");
            System.out.print("Seçiminiz: ");

            if (!scanner.hasNextLine()) {
                return;
            }
            String secim = scanner.nextLine().trim();

            if ("0".equals(secim)) {
                return;
            } else if ("1".equals(secim) && dagitimPaneli != null) {
                dagitimPaneli.calistir();
            } else if ("1".equals(secim) && rol == Rol.GOREVLI) {
                musteriPaneli.calistir();
            } else if ("2".equals(secim) && rol == Rol.GOREVLI) {
                kargoPaneli.calistir();
            } else if ("3".equals(secim) && dagitimPaneli == null) {
                takipPaneli.calistir();
            } else {
                System.out.println("Geçersiz seçim. Lütfen menüdeki numaralardan birini girin.");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Path veriKlasoru = Path.of(
                System.getProperty("user.home"), ".kargo-takip-sistemi");
        KargoDeposu kargoDeposu = new DosyaKargoDeposu(
                veriKlasoru.resolve("kargolar.dat"));
        TakipNoUretici uretici = new HashTakipNoUretici();
        MusteriYonetilebilir musteriServisi = new MusteriServisi(
                new DosyaMusteriDeposu(veriKlasoru.resolve("musteriler.dat")));
        KargoYonetilebilir kargoServisi = new KargoServisi(kargoDeposu, uretici);
        KargoSorgulanabilir takipServisi = new TakipServisi(kargoDeposu);

        Rol rol = new GirisPaneli(scanner).rolSec();

        KargoGorevlisi gorevli = null;
        GorevliHesapDeposu gorevliHesapDeposu = null;
        if (rol == Rol.GOREVLI) {
            gorevliHesapDeposu = VarsayilanGorevliler.kaliciDepoyuHazirla(
                    veriKlasoru.resolve("gorevli-hesaplar.dat"));
            gorevli = GorevliGirisPaneliKonsol.girisYap(
                    scanner,
                    gorevliHesapDeposu);
            if (gorevli == null) {
                return;
            }
        }

        new AnaPencereKonsol(
                scanner,
                rol,
                takipServisi,
                musteriServisi,
                kargoServisi,
                gorevli,
                gorevliHesapDeposu)
                .calistir();
    }

}