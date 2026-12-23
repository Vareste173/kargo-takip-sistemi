package kargo.ui;

import java.util.Scanner;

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
 * Konsol sürümünün ana sınıfı. Somut sınıfları yalnızca burada oluşturur ve
 * arayüz olarak konsol panellerine verir (bileşim kökü).
 */
public class AnaPencereKonsol {

    private final Scanner scanner;
    private final Rol rol;
    private final MusteriPaneli musteriPaneli;
    private final KargoPaneliTerminal kargoPaneli;
    private final TakipPaneli takipPaneli;

    public AnaPencereKonsol(
            Scanner scanner,
            Rol rol,
            KargoSorgulanabilir takipServisi,
            MusteriYonetilebilir musteriServisi,
            KargoYonetilebilir kargoServisi,
            KargoGorevlisi gorevli) {
        if (scanner == null || rol == null || takipServisi == null) {
            throw new IllegalArgumentException("Okuyucu, rol ve takip servisi boş olamaz.");
        }
        if (rol == Rol.GOREVLI
                && (musteriServisi == null || kargoServisi == null || gorevli == null)) {
            throw new IllegalArgumentException("Görevli ekranı için servisler ve görevli gerekli.");
        }
        this.scanner = scanner;
        this.rol = rol;
        this.takipPaneli = new TakipPaneli(scanner, takipServisi);
        if (rol == Rol.GOREVLI) {
            this.musteriPaneli = new MusteriPaneli(scanner, musteriServisi);
            this.kargoPaneli = new KargoPaneliTerminal(scanner, kargoServisi, musteriServisi, gorevli);
        } else {
            this.musteriPaneli = null;
            this.kargoPaneli = null;
        }
    }

    public void calistir() {
        while (true) {
            System.out.println("=== Kargo Takip Sistemi ===");
            if (rol == Rol.GOREVLI) {
                System.out.println("1. Müşteri işlemleri");
                System.out.println("2. Kargo işlemleri");
            }
            System.out.println("3. Kargo takip");
            System.out.println("0. Çıkış");
            System.out.print("Seçiminiz: ");

            if (!scanner.hasNextLine()) {
                return;
            }
            String secim = scanner.nextLine().trim();

            if ("0".equals(secim)) {
                return;
            } else if ("1".equals(secim) && rol == Rol.GOREVLI) {
                musteriPaneli.calistir();
            } else if ("2".equals(secim) && rol == Rol.GOREVLI) {
                kargoPaneli.calistir();
            } else if ("3".equals(secim)) {
                takipPaneli.calistir();
            } else {
                System.out.println("Geçersiz seçim. Lütfen menüdeki numaralardan birini girin.");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        KargoDeposu kargoDeposu = new BellekKargoDeposu();
        TakipNoUretici uretici = new HashTakipNoUretici();
        MusteriYonetilebilir musteriServisi = new MusteriServisi(new BellekMusteriDeposu());
        KargoYonetilebilir kargoServisi = new KargoServisi(kargoDeposu, uretici);
        KargoSorgulanabilir takipServisi = new TakipServisi(kargoDeposu);

        Rol rol = new GirisPaneli(scanner).rolSec();

        KargoGorevlisi gorevli = null;
        if (rol == Rol.GOREVLI) {
            gorevli = gorevliBilgisiAl(scanner);
            if (gorevli == null) {
                return;
            }
        }

        new AnaPencereKonsol(scanner, rol, takipServisi, musteriServisi, kargoServisi, gorevli)
                .calistir();
    }

    private static KargoGorevlisi gorevliBilgisiAl(Scanner scanner) {
        System.out.println("--- Görevli Bilgileri ---");
        while (true) {
            String adSoyad = oku(scanner, "Ad soyad: ");
            String telefon = oku(scanner, "Telefon: ");
            String sicilNo = oku(scanner, "Sicil no: ");
            String sehir = oku(scanner, "Şehir: ");
            String ilce = oku(scanner, "İlçe: ");
            String subeAdi = oku(scanner, "Şube adı: ");
            if (adSoyad == null || telefon == null || sicilNo == null
                    || sehir == null || ilce == null || subeAdi == null) {
                return null;
            }
            try {
                return new SubeGorevlisi(adSoyad, telefon, sicilNo, new Konum(sehir, ilce, subeAdi));
            } catch (IllegalArgumentException e) {
                System.out.println("Hata: " + e.getMessage() + " Lütfen tekrar girin.");
            }
        }
    }

    private static String oku(Scanner scanner, String soru) {
        System.out.print(soru);
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}
