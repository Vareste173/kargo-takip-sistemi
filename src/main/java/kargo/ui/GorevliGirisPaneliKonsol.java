package kargo.ui;

import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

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
                        System.out.println(
                                "Görevli kaydedildi. Başka görevli ekleyebilir veya giriş yapabilirsiniz.");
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
        String sehir = sehirOku(scanner);
        String subeAdi = sehir == null ? null : subeOku(scanner, sehir);
        GorevliTuru tur = turOku(scanner);
        if (adSoyad == null || sehir == null || subeAdi == null || tur == null) {
            return null;
        }
        try {
            Optional<GorevliHesabi> mevcut = hesapDeposu.bul(adSoyad, sehir, subeAdi);
            if (mevcut.isPresent()) {
                System.out.println("Bu ad soyad ve şube ile kayıtlı hesap zaten var.");
                return null;
            }
            String sicilNo = "HESAP-" + UUID.randomUUID();
            GorevliHesabi hesap = new GorevliHesabi(
                    adSoyad,
                    sehir,
                    TurkiyeSubeleri.ilceyiGetir(sehir, subeAdi),
                    subeAdi,
                    tur,
                    sicilNo);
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
        String sehir = sehirOku(scanner);
        String subeAdi = sehir == null ? null : subeOku(scanner, sehir);
        if (adSoyad == null || sehir == null || subeAdi == null) {
            return null;
        }
        Optional<GorevliHesabi> hesap = hesapDeposu.bul(adSoyad, sehir, subeAdi);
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
        Konum sube = new Konum(hesap.getSehir(), hesap.getIlce(), hesap.getSubeAdi());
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

    private static String sehirOku(Scanner scanner) {
        return secenekOku(scanner, "İl seçin:", TurkiyeSubeleri.sehirleriGetir());
    }

    private static String subeOku(Scanner scanner, String sehir) {
        return secenekOku(scanner, "Şube seçin:", TurkiyeSubeleri.subeleriGetir(sehir));
    }

    private static String secenekOku(
            Scanner scanner,
            String baslik,
            java.util.List<String> secenekler) {
        while (true) {
            System.out.println(baslik);
            for (int i = 0; i < secenekler.size(); i++) {
                System.out.println((i + 1) + ". " + secenekler.get(i));
            }
            System.out.print("Seçiminiz: ");
            if (!scanner.hasNextLine()) {
                return null;
            }
            try {
                int secim = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (secim >= 0 && secim < secenekler.size()) {
                    return secenekler.get(secim);
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Geçersiz seçim.");
        }
    }
}
