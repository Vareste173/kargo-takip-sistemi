package kargo.kargo;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.takip.HashTakipNoUretici;

public class KargoServisiTest {

    public static void main(String[] args) {
        kargoOlusturmaVeKaydetmeTesti();
        durumVeKonumGuncellemeTesti();
        gorevliSubesiDisindaKonumReddedilirTesti();
        teslimEdilmisKargoGuncellemeEngeliTesti();
        takipNumarasiBoslukTemizlemeTesti();

        System.out.println("KTS-30 testleri basarili.");
    }

    private static void kargoOlusturmaVeKaydetmeTesti() {
        Konum konum = testKonumu();
        KargoGorevlisi gorevli = testGorevlisi(konum);
        Gonderici gonderici = testGondericisi();
        Alici alici = testAlicisi();
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());

        String takipNo = servis.kargoOlustur(gonderici, alici, gorevli);

        Kargo kargo = depo.bul(takipNo);
        if (kargo == null) {
            throw new AssertionError("Olusturulan kargo depoya kaydedilmedi.");
        }
        if (!takipNo.equals(kargo.getTakipNo())) {
            throw new AssertionError("Kargo takip numarasi beklenenle eslesmiyor.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.KAYIT_ALINDI) {
            throw new AssertionError("Yeni kargonun ilk durumu KAYIT_ALINDI olmalidir.");
        }
        if (kargo.getHareketler().size() != 1) {
            throw new AssertionError("Yeni kargoda bir ilk hareket olmalidir.");
        }
        Konum ilkKonum = kargo.getHareketler().get(0).getKonum();
        if (!konum.getSubeAdi().equals(ilkKonum.getSubeAdi())) {
            throw new AssertionError("Yeni kargo görevlinin şubesinde oluşturulmalıdır.");
        }
    }

    private static void durumVeKonumGuncellemeTesti() {
        Konum konum = testKonumu();
        Konum yeniKonum = new Konum("Istanbul", "Kadikoy", "Merkez Subesi");
        KargoGorevlisi gorevli = testGorevlisi(konum);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                gorevli);

        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIMDA,
                yeniKonum,
                "Dagitim aracina verildi.",
                gorevli);

        Kargo kargo = depo.bul(takipNo);
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new AssertionError("Kargo durumu DAGITIMDA olarak guncellenmedi.");
        }
        if (kargo.getHareketler().size() != 2) {
            throw new AssertionError("Durum guncellemesinde yeni hareket eklenmedi.");
        }
        KargoHareketi sonHareket = kargo.getHareketler().get(1);
        if (!yeniKonum.getSehir().equals(sonHareket.getKonum().getSehir())
                || !yeniKonum.getIlce().equals(sonHareket.getKonum().getIlce())
                || !yeniKonum.getSubeAdi().equals(sonHareket.getKonum().getSubeAdi())) {
            throw new AssertionError("Hareketin konumu guncellenmedi.");
        }
        if (!"Dagitim aracina verildi.".equals(sonHareket.getAciklama())) {
            throw new AssertionError("Hareket aciklamasi guncellenmedi.");
        }
    }

    private static void gorevliSubesiDisindaKonumReddedilirTesti() {
        Konum sube = testKonumu();
        KargoGorevlisi gorevli = testGorevlisi(sube);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(testGondericisi(), testAlicisi(), gorevli);

        try {
            servis.durumVeKonumGuncelle(
                    takipNo,
                    KargoDurumu.DAGITIMDA,
                    new Konum("Elazığ", "Merkez", "Elazığ Şubesi"),
                    "Dağıtıma çıktı.",
                    gorevli);
            throw new AssertionError("Görevlinin şubesi dışındaki konum kabul edildi.");
        } catch (IllegalArgumentException beklenen) {
            if (depo.bul(takipNo).getHareketler().size() != 1) {
                throw new AssertionError("Reddedilen konum kargo hareketine eklendi.");
            }
        }
    }

    private static void teslimEdilmisKargoGuncellemeEngeliTesti() {
        Konum konum = testKonumu();
        KargoGorevlisi gorevli = testGorevlisi(konum);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                gorevli);

        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.TESLIM_EDILDI,
                konum,
                "Kargo teslim edildi.",
                gorevli);

        try {
            servis.durumVeKonumGuncelle(
                    takipNo,
                    KargoDurumu.SUBEDE,
                    konum,
                    "Teslim sonrasi gecersiz guncelleme.",
                    gorevli);
            throw new AssertionError("Teslim edilmis kargo guncellenebildi.");
        } catch (TeslimEdilmisKargoException beklenen) {
            if (!takipNo.equals(beklenen.getTakipNo())) {
                throw new AssertionError("Teslim istisnasindaki takip numarasi hatali.");
            }
        }
    }

    private static void takipNumarasiBoslukTemizlemeTesti() {
        Konum konum = testKonumu();
        KargoGorevlisi gorevli = testGorevlisi(konum);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                gorevli);

        servis.durumVeKonumGuncelle(
                "  " + takipNo + "  ",
                KargoDurumu.SUBEDE,
                konum,
                "Bosluklu takip numarasi.",
                gorevli);

        if (depo.bul(takipNo).getGuncelDurum() != KargoDurumu.SUBEDE) {
            throw new AssertionError("Bosluklu takip numarasiyla guncelleme yapilamadi.");
        }
    }

    private static Konum testKonumu() {
        return new Konum("Ankara", "Cankaya", "Merkez Subesi");
    }

    private static KargoGorevlisi testGorevlisi(Konum konum) {
        return new SubeGorevlisi(
                "Test Gorevlisi",
                "5551112233",
                "G-1",
                konum);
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
