package kargo.ui;

import java.util.Optional;
import java.util.Scanner;

import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.Konum;
import kargo.kargo.SubeGorevlisi;

public final class GorevliGirisPaneliKonsol {

    private GorevliGirisPaneliKonsol() {
    }

    public static KargoGorevlisi girisYap(
            Scanner scanner,
            GorevliHesapDeposu hesapDeposu) {
        if (scanner == null || hesapDeposu == null) {
            throw new IllegalArgumentException("Okuyucu ve hesap deposu boş olamaz.");
        }
        while (true) {
            System.out.println("1. Kayıt Ol");
            System.out.println("2. Giriş Yap");
            System.out.println("0. İptal");
            System.out.print("Seçiminiz: ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    KargoGorevlisi gorevli = kayitOl(scanner, hesapDeposu);
                    if (gorevli != null) {
                        return gorevli;
                    }
                }
                case "2" -> {
                    KargoGorevlisi gorevli = giris(scanner, hesapDeposu);
                    if (gorevli != null) {
                        return gorevli;
                    }
                }
                case "0" -> {
                    return null;
                }
                default -> System.out.println("Geçersiz seçim.");
            }
        }
    }

    private static KargoGorevlisi kayitOl(
            Scanner scanner,
            GorevliHesapDeposu hesapDeposu) {
        String adSoyad = oku(scanner, "Ad soyad: ");
        String subeAdi = oku(scanner, "Şube adı: ");
        GorevliTuru tur = turOku(scanner);
        if (adSoyad == null || subeAdi == null || tur == null) {
            return null;
        }
        try {
            Optional<GorevliHesabi> mevcut = hesapDeposu.bul(adSoyad, subeAdi);
            if (mevcut.isPresent()) {
                System.out.println("Bu ad soyad ve şube ile kayıtlı hesap zaten var.");
                return null;
            }
            String sicilNo = "HESAP-" + Math.abs(
                    (adSoyad.trim() + "|" + subeAdi.trim()).hashCode());
            GorevliHesabi hesap = new GorevliHesabi(adSoyad, subeAdi, tur, sicilNo);
            hesapDeposu.kaydet(hesap);
            return gorevliOlustur(hesap);
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
            return null;
        }
    }

    private static KargoGorevlisi giris(
            Scanner scanner,
            GorevliHesapDeposu hesapDeposu) {
        String adSoyad = oku(scanner, "Ad soyad: ");
        String subeAdi = oku(scanner, "Şube adı: ");
        if (adSoyad == null || subeAdi == null) {
            return null;
        }
        Optional<GorevliHesabi> hesap = hesapDeposu.bul(adSoyad, subeAdi);
        if (hesap.isEmpty()) {
            System.out.println("Ad soyad veya şube bulunamadı.");
            return null;
        }
        return gorevliOlustur(hesap.get());
    }

    private static GorevliTuru turOku(Scanner scanner) {
        while (true) {
            System.out.println("1. Şube görevlisi");
            System.out.println("2. Dağıtım görevlisi");
            System.out.print("Görevli türü: ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            String secim = scanner.nextLine().trim();
            if ("1".equals(secim)) {
                return GorevliTuru.SUBE_GOREVLISI;
            }
            if ("2".equals(secim)) {
                return GorevliTuru.DAGITIM_GOREVLISI;
            }
            System.out.println("Geçersiz seçim.");
        }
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

    private static String oku(Scanner scanner, String soru) {
        System.out.print(soru);
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}
