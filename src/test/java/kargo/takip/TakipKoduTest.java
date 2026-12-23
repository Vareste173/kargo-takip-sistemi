package kargo.takip;

import java.util.HashSet;
import java.util.Set;

import kargo.kargo.BellekKargoDeposu;
import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoDeposu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoServisi;
import kargo.kargo.SubeGorevlisi;
import kargo.kargo.Konum;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class TakipKoduTest {

    public static void main(String[] args) {
        gecersizTakipKoduTesti();
        bosTakipKoduTesti();
        gecerliTakipKoduTesti();
        takipKoduBoslukTemizlemeTesti();
        tekrarlananTakipKoduTesti();
        takipKoduUreticiBosMusteriTesti();

        System.out.println("KTS-31 testleri basarili.");
    }

    private static void gecersizTakipKoduTesti() {
        TakipServisi takipServisi = new TakipServisi(new BellekKargoDeposu());

        try {
            takipServisi.takipBilgisiGetir("TK0000000000");
            throw new AssertionError("Olmayan takip numarasi sorgulanabildi.");
        } catch (KargoBulunamadiException beklenen) {
            if (!"TK0000000000".equals(beklenen.getTakipNo())) {
                throw new AssertionError("Istisnadaki takip numarasi hatali.");
            }
        }
    }

    private static void bosTakipKoduTesti() {
        TakipServisi takipServisi = new TakipServisi(new BellekKargoDeposu());
        String[] gecersizKodlar = {null, "", "   "};

        for (String kod : gecersizKodlar) {
            try {
                takipServisi.takipBilgisiGetir(kod);
                throw new AssertionError("Bos takip numarasi sorgulanabildi.");
            } catch (KargoBulunamadiException beklenen) {
                // beklenen durum
            }
        }
    }

    private static void gecerliTakipKoduTesti() {
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(depo, new HashTakipNoUretici());
        TakipServisi takipServisi = new TakipServisi(depo);
        String takipNo = kargoServisi.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                testGorevlisi());

        TakipGorunumu gorunum = takipServisi.takipBilgisiGetir(takipNo);

        if (!takipNo.equals(gorunum.getTakipNo())) {
            throw new AssertionError("Takip gorunumundeki takip numarasi hatali.");
        }
        if (!"Test Gonderici".equals(gorunum.getGondericiAdi())
                || !"Test Alici".equals(gorunum.getAliciAdi())) {
            throw new AssertionError("Takip gorunumundeki gonderici veya alici hatali.");
        }
        if (gorunum.getHareketGecmisi().size() != 1) {
            throw new AssertionError("Yeni kargonun hareket gecmisinde bir kayit olmalidir.");
        }
    }

    private static void takipKoduBoslukTemizlemeTesti() {
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(depo, new HashTakipNoUretici());
        TakipServisi takipServisi = new TakipServisi(depo);
        String takipNo = kargoServisi.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                testGorevlisi());

        TakipGorunumu gorunum = takipServisi.takipBilgisiGetir("  " + takipNo + "  ");

        if (!takipNo.equals(gorunum.getTakipNo())) {
            throw new AssertionError("Bosluklu takip numarasiyla sorgu yapilamadi.");
        }
    }

    private static void tekrarlananTakipKoduTesti() {
        HashTakipNoUretici uretici = new HashTakipNoUretici();
        Gonderici gonderici = testGondericisi();
        Alici alici = testAlicisi();
        int adet = 5000;
        Set<String> uretilenler = new HashSet<>();

        // Ayni gonderici ve alici icin art arda uretilen numaralar hic tekrar etmemelidir.
        for (int i = 0; i < adet; i++) {
            String takipNo = uretici.takipNoUret(gonderici, alici);
            if (!uretilenler.add(takipNo)) {
                throw new AssertionError("Takip numarasi tekrar uretildi: " + takipNo);
            }
        }
        if (uretilenler.size() != adet) {
            throw new AssertionError("Uretilen benzersiz takip numarasi sayisi hatali.");
        }

        String ornek = uretilenler.iterator().next();
        if (!ornek.matches("TK\\d{10}")) {
            throw new AssertionError("Takip numarasi bicimi hatali: " + ornek);
        }
    }

    private static void takipKoduUreticiBosMusteriTesti() {
        HashTakipNoUretici uretici = new HashTakipNoUretici();

        try {
            uretici.takipNoUret(null, testAlicisi());
            throw new AssertionError("Gondericisiz takip numarasi uretildi.");
        } catch (IllegalArgumentException beklenen) {
            // beklenen durum
        }

        try {
            uretici.takipNoUret(testGondericisi(), null);
            throw new AssertionError("Alicisiz takip numarasi uretildi.");
        } catch (IllegalArgumentException beklenen) {
            // beklenen durum
        }
    }

    private static KargoGorevlisi testGorevlisi() {
        return new SubeGorevlisi(
                "Test Gorevlisi",
                "5551112233",
                "G-1",
                new Konum("Ankara", "Cankaya", "Merkez Subesi"));
    }

    private static Gonderici testGondericisi() {
        return new Gonderici(
                "Test Gonderici",
                "5552223344",
                "Test Gonderici Adresi");
    }

    private static Alici testAlicisi() {
        return new Alici(
                "Test Alici",
                "5553334455",
                "Test Alici Adresi");
    }
}
