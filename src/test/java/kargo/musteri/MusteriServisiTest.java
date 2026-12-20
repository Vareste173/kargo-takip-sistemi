package kargo.musteri;

public class MusteriServisiTest {

    public static void main(String[] args) {
        gondericiEklemeVeBulmaTesti();
        aliciEklemeVeBulmaTesti();
        telefonBoslukTemizlemeTesti();
        ayniTelefonEngeliTesti();
        gondericiVeAliciAyriDepolanirTesti();
        bosDegerlerReddedilirTesti();
        kayitsizTelefonTesti();
        bosDepoReddedilirTesti();

        System.out.println("KTS-29 testleri basarili.");
    }

    private static MusteriServisi yeniServis() {
        return new MusteriServisi(new BellekMusteriDeposu());
    }

    private static void gondericiEklemeVeBulmaTesti() {
        MusteriServisi servis = yeniServis();

        Gonderici eklenen = servis.gondericiEkle("Ali Veli", "5551112233", "Malatya");

        if (!"Ali Veli".equals(eklenen.getAdSoyad())) {
            throw new AssertionError("Gonderici adi beklenenle eslesmiyor.");
        }
        Gonderici bulunan = servis.gondericiBul("5551112233").orElse(null);
        if (bulunan == null) {
            throw new AssertionError("Eklenen gonderici bulunamadi.");
        }
        if (!"Malatya".equals(bulunan.getAdres())) {
            throw new AssertionError("Gonderici adresi beklenenle eslesmiyor.");
        }
    }

    private static void aliciEklemeVeBulmaTesti() {
        MusteriServisi servis = yeniServis();

        servis.aliciEkle("Ayse Yilmaz", "5554445566", "Istanbul Kadikoy");

        Alici bulunan = servis.aliciBul("5554445566").orElse(null);
        if (bulunan == null) {
            throw new AssertionError("Eklenen alici bulunamadi.");
        }
        if (!"Istanbul Kadikoy".equals(bulunan.getTeslimAdresi())) {
            throw new AssertionError("Alici teslim adresi beklenenle eslesmiyor.");
        }
    }

    private static void telefonBoslukTemizlemeTesti() {
        MusteriServisi servis = yeniServis();
        servis.gondericiEkle("Ali Veli", "  5551112233  ", "Malatya");

        if (servis.gondericiBul("5551112233").isEmpty()) {
            throw new AssertionError("Bosluklu eklenen telefon temiz haliyle bulunmalidir.");
        }
        if (servis.gondericiBul("  5551112233 ").isEmpty()) {
            throw new AssertionError("Bosluklu aranan telefon bulunmalidir.");
        }
    }

    private static void ayniTelefonEngeliTesti() {
        MusteriServisi servis = yeniServis();
        servis.gondericiEkle("Ali Veli", "5551112233", "Malatya");
        servis.aliciEkle("Ayse Yilmaz", "5554445566", "Istanbul");

        hataBekle(() -> servis.gondericiEkle("Baska Kisi", "5551112233", "Ankara"),
                "Ayni telefonla ikinci gonderici reddedilmelidir.");
        hataBekle(() -> servis.aliciEkle("Baska Kisi", "5554445566", "Ankara"),
                "Ayni telefonla ikinci alici reddedilmelidir.");

        String ad = servis.gondericiBul("5551112233").orElseThrow().getAdSoyad();
        if (!"Ali Veli".equals(ad)) {
            throw new AssertionError("Reddedilen kayit eski kaydi degistirmemelidir.");
        }
    }

    private static void gondericiVeAliciAyriDepolanirTesti() {
        MusteriServisi servis = yeniServis();
        servis.gondericiEkle("Ali Veli", "5551112233", "Malatya");

        if (servis.aliciBul("5551112233").isPresent()) {
            throw new AssertionError("Gonderici olarak eklenen kisi alici olarak bulunmamalidir.");
        }
        servis.aliciEkle("Ayse Yilmaz", "5551112233", "Istanbul");
        if (servis.aliciBul("5551112233").isEmpty()) {
            throw new AssertionError("Ayni telefon alici olarak da kaydedilebilmelidir.");
        }
    }

    private static void bosDegerlerReddedilirTesti() {
        MusteriServisi servis = yeniServis();

        hataBekle(() -> servis.gondericiEkle(null, "5551112233", "Malatya"), "Null ad reddedilmelidir.");
        hataBekle(() -> servis.gondericiEkle("   ", "5551112233", "Malatya"), "Bos ad reddedilmelidir.");
        hataBekle(() -> servis.gondericiEkle("Ali Veli", "", "Malatya"), "Bos telefon reddedilmelidir.");
        hataBekle(() -> servis.gondericiEkle("Ali Veli", "5551112233", " "), "Bos adres reddedilmelidir.");
        hataBekle(() -> servis.aliciEkle("Ayse", "5554445566", null), "Null teslim adresi reddedilmelidir.");

        if (servis.gondericiBul("5551112233").isPresent()) {
            throw new AssertionError("Hatali kayit depoya girmemelidir.");
        }
    }

    private static void kayitsizTelefonTesti() {
        MusteriServisi servis = yeniServis();

        if (servis.gondericiBul("0000000000").isPresent()) {
            throw new AssertionError("Kayitsiz gonderici bulunmamalidir.");
        }
        if (servis.aliciBul("0000000000").isPresent()) {
            throw new AssertionError("Kayitsiz alici bulunmamalidir.");
        }
    }

    private static void bosDepoReddedilirTesti() {
        hataBekle(() -> new MusteriServisi(null), "Null depo reddedilmelidir.");
    }

    private static void hataBekle(Runnable islem, String mesaj) {
        try {
            islem.run();
        } catch (IllegalArgumentException beklenen) {
            return;
        }
        throw new AssertionError(mesaj);
    }
}