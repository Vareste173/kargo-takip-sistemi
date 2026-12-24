package kargo.kargo;

import java.util.Set;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.takip.HashTakipNoUretici;
import kargo.ui.TurkiyeSubeleri;

public class KargoServisiTest {

    public static void main(String[] args) {
        kargoOlusturmaVeKaydetmeTesti();
        durumVeKonumGuncellemeTesti();
        ayniSubeIciTeslimDagitimaCikarTesti();
        gorevliSubesiDisindaKonumReddedilirTesti();
        cikisSonrasiYalnizcaVarisSubesiIslemYapabilir();
        takipNumarasiCarpismasiVarOlanKargoyuEzmez();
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

        String takipNo = servis.kargoOlustur(
                gonderici,
                alici,
                "Cam vazo",
                "Dikkatli taşınmalı.",
                Set.of(KargoOzelligi.KIRILABILIR, KargoOzelligi.AGIR),
                gorevli);

        Kargo kargo = depo.bul(takipNo);
        if (kargo == null) {
            throw new AssertionError("Olusturulan kargo depoya kaydedilmedi.");
        }
        if (!takipNo.equals(kargo.getTakipNo())) {
            throw new AssertionError("Kargo takip numarasi beklenenle eslesmiyor.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.SUBEDE) {
            throw new AssertionError("Yeni kargo doğrudan kayıt şubesinde başlamalıdır.");
        }
        if (kargo.getHareketler().size() != 1) {
            throw new AssertionError("Yeni kargoda bir ilk hareket olmalidir.");
        }
        Konum ilkKonum = kargo.getHareketler().get(0).getKonum();
        if (!konum.getSubeAdi().equals(ilkKonum.getSubeAdi())) {
            throw new AssertionError("Yeni kargo görevlinin şubesinde oluşturulmalıdır.");
        }
        if (!"Dikkatli taşınmalı.".equals(kargo.getAciklama())
                || !kargo.getOzellikler().equals(
                        Set.of(KargoOzelligi.KIRILABILIR, KargoOzelligi.AGIR))) {
            throw new AssertionError("Kargo açıklaması ve özellikleri saklanmadı.");
        }
    }

    private static void durumVeKonumGuncellemeTesti() {
        Konum cikisSubesi = testKonumu();
        Konum transferSubesi = new Konum("Elazığ", "Merkez", "Elazığ Merkez Şube");
        String malatyaSubesi =
                TurkiyeSubeleri.varisSubesiniBul("Malatya", "Battalgazi");
        Konum varisSubesi = new Konum(
                "Malatya",
                TurkiyeSubeleri.ilceyiGetir("Malatya", malatyaSubesi),
                malatyaSubesi);
        KargoGorevlisi gorevli = testGorevlisi(cikisSubesi);
        KargoGorevlisi transferGorevlisi = testGorevlisi(transferSubesi);
        KargoGorevlisi varisGorevlisi = testGorevlisi(varisSubesi);
        DagitimGorevlisi dagitimGorevlisi = new DagitimGorevlisi(
                "Dağıtım Görevlisi", "5551110000", "D-1", varisSubesi);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                "",
                "",
                Set.of(),
                varisSubesi,
                gorevli);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.SUBEDEN_CIKTI,
                transferSubesi,
                "Şubeden çıktı.",
                gorevli);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.TRANSFER_MERKEZINE_GIDIYOR,
                transferSubesi,
                "Transfer merkezine giriyor.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.TRANSFER_MERKEZINDE,
                transferSubesi,
                "Transfer merkezinde.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIM_SUBESINE_GIDIYOR,
                varisSubesi,
                "Dağıtım şubesine gidiyor.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIM_SUBESINDE,
                varisSubesi,
                "Dağıtım şubesinde.",
                varisGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIMDA,
                varisSubesi,
                "Dağıtımda.",
                varisGorevlisi,
                dagitimGorevlisi);

        Kargo kargo = depo.bul(takipNo);
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new AssertionError("Kargo durumu DAGITIMDA olarak guncellenmedi.");
        }

        if (kargo.getHareketler().size() != 7) {
            throw new AssertionError("Durum guncellemesinde yeni hareket eklenmedi.");
        }
        KargoHareketi sonHareket = kargo.getHareketler().get(6);
        if (!varisSubesi.getSehir().equals(sonHareket.getKonum().getSehir())
                || !varisSubesi.getIlce().equals(sonHareket.getKonum().getIlce())
                || !varisSubesi.getSubeAdi().equals(sonHareket.getKonum().getSubeAdi())) {
            throw new AssertionError("Hareketin konumu guncellenmedi.");
        }
        if (!"Dağıtımda.".equals(sonHareket.getAciklama())) {
            throw new AssertionError("Hareket durumu geçmişe yazılmadı.");
        }
    }

    private static void ayniSubeIciTeslimDagitimaCikarTesti() {
        Konum konum = testKonumu();
        KargoGorevlisi gorevli = testGorevlisi(konum);
        DagitimGorevlisi dagitimGorevlisi = new DagitimGorevlisi(
                "Dağıtım Görevlisi", "5551110000", "D-LOCAL", konum);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                "",
                "",
                Set.of(),
                konum,
                gorevli);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIMDA,
                konum,
                "Dağıtımda.",
                gorevli,
                dagitimGorevlisi);
        if (depo.bul(takipNo).getGuncelDurum() != KargoDurumu.DAGITIMDA
                || !dagitimGorevlisi.getSicilNo().equals(
                        depo.bul(takipNo).getDagitimGorevlisiSicilNo())) {
            throw new AssertionError("Aynı şubedeki teslim dağıtıma çıkarılamadı.");
        }
    }

    private static void cikisSonrasiYalnizcaVarisSubesiIslemYapabilir() {
        Konum cikisSubesi = testKonumu();
        Konum transferSubesi = new Konum("Elazığ", "Merkez", "Elazığ Merkez Şube");
        String varisSubeAdi = TurkiyeSubeleri.varisSubesiniBul("Malatya", "Battalgazi");
        Konum varisSubesi = new Konum(
                "Malatya",
                TurkiyeSubeleri.ilceyiGetir("Malatya", varisSubeAdi),
                varisSubeAdi);
        KargoGorevlisi cikisGorevlisi = testGorevlisi(cikisSubesi);
        KargoGorevlisi transferGorevlisi = testGorevlisi(transferSubesi);
        KargoGorevlisi varisGorevlisi = new SubeGorevlisi(
                "Varış Görevlisi", "5553334455", "V-1", varisSubesi);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                "Paket",
                "Varış şubesi test paketi.",
                Set.of(),
                varisSubesi,
                cikisGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.SUBEDEN_CIKTI,
                transferSubesi,
                "Kargo transfer şubesine sevk edildi.",
                cikisGorevlisi);

        try {
            servis.durumVeKonumGuncelle(
                    takipNo,
                    KargoDurumu.TRANSFER_MERKEZINE_GIDIYOR,
                    transferSubesi,
                    "Çıkış şubesi tekrar güncellemeye çalıştı.",
                    cikisGorevlisi);
            throw new AssertionError("Çıkış şubesi sevk sonrası kargoyu değiştirebildi.");
        } catch (IllegalArgumentException beklenen) {
            if (depo.bul(takipNo).getHareketler().size() != 2) {
                throw new AssertionError("Reddedilen çıkış şubesi güncellemesi kaydedildi.");
            }
        }

        Konum yanlisVarisSubesi = new Konum(
                "Konya", "Merkez", "Konya Merkez Şube");
        KargoGorevlisi yanlisVarisGorevlisi = new SubeGorevlisi(
                "Yanlış Varış Görevlisi", "5554445566", "Y-1", yanlisVarisSubesi);
        try {
            servis.durumVeKonumGuncelle(
                    takipNo,
                    KargoDurumu.TRANSFER_MERKEZINE_GIDIYOR,
                    yanlisVarisSubesi,
                    "Yanlış şube işlem yapmaya çalıştı.",
                    yanlisVarisGorevlisi);
            throw new AssertionError("Yanlış şube kargo üzerinde işlem yapabildi.");
        } catch (IllegalArgumentException beklenen) {
            if (depo.bul(takipNo).getHareketler().size() != 2) {
                throw new AssertionError("Yanlış şubenin güncellemesi kaydedildi.");
            }
        }

        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.TRANSFER_MERKEZINE_GIDIYOR,
                transferSubesi,
                "Transfer merkezine giriyor.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.TRANSFER_MERKEZINDE,
                transferSubesi,
                "Transfer merkezinde.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIM_SUBESINE_GIDIYOR,
                varisSubesi,
                "Dağıtım şubesine sevk edildi.",
                transferGorevlisi);

        try {
            servis.durumVeKonumGuncelle(
                    takipNo,
                    KargoDurumu.DAGITIM_SUBESINDE,
                    varisSubesi,
                    "Transfer şubesi farklı konumda işlem denedi.",
                    transferGorevlisi);
            throw new AssertionError("Transfer şubesi sevk sonrası işlem yapabildi.");
        } catch (IllegalArgumentException beklenen) {
            if (depo.bul(takipNo).getHareketler().size() != 5) {
                throw new AssertionError("Reddedilen transfer şubesi işlemi kaydedildi.");
            }
        }

        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIM_SUBESINDE,
                varisSubesi,
                "Varış şubesi kargoyu kabul etti.",
                varisGorevlisi);
        if (depo.bul(takipNo).getHareketler().size() != 6
                || !varisSubesi.getSubeAdi().equals(
                        depo.bul(takipNo).getHareketler().get(5).getKonum().getSubeAdi())) {
            throw new AssertionError("Varış şubesi kargoyu teslim alamadı.");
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
        Konum transferKonumu = new Konum("Elazığ", "Merkez", "Elazığ Merkez Şube");
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                "",
                "",
                Set.of(),
                konum,
                gorevli);
        DagitimGorevlisi dagitimGorevlisi = new DagitimGorevlisi(
                "Dağıtım Görevlisi", "5554440000", "D-2", konum);
        dagitimaHazirla(servis, takipNo, gorevli, transferKonumu, konum, dagitimGorevlisi);
        servis.teslimKoduOlustur(takipNo, dagitimGorevlisi);
        servis.teslimEt(takipNo, depo.bul(takipNo).getTeslimKodu(), dagitimGorevlisi);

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
        Konum transferKonumu = new Konum("Elazığ", "Merkez", "Elazığ Merkez Şube");
        KargoGorevlisi gorevli = testGorevlisi(konum);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                testGondericisi(),
                testAlicisi(),
                gorevli);

        servis.durumVeKonumGuncelle(
                "  " + takipNo + "  ",
                KargoDurumu.SUBEDEN_CIKTI,
                transferKonumu,
                "Bosluklu takip numarasi.",
                gorevli);

        if (depo.bul(takipNo).getGuncelDurum() != KargoDurumu.SUBEDEN_CIKTI
                || !depo.bul(takipNo).getGuncelKonum().getSubeAdi()
                        .equals(transferKonumu.getSubeAdi())) {
            throw new AssertionError("Bosluklu takip numarasiyla guncelleme yapilamadi.");
        }
    }

    private static void dagitimaHazirla(
            KargoServisi servis,
            String takipNo,
            KargoGorevlisi cikisGorevlisi,
            Konum transferKonumu,
            Konum varisKonumu,
            DagitimGorevlisi dagitimGorevlisi) {
        KargoGorevlisi transferGorevlisi = testGorevlisi(transferKonumu);
        KargoGorevlisi varisGorevlisi = testGorevlisi(varisKonumu);
        servis.durumVeKonumGuncelle(
                takipNo, KargoDurumu.SUBEDEN_CIKTI, transferKonumu, "Şubeden çıktı.", cikisGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.TRANSFER_MERKEZINE_GIDIYOR,
                transferKonumu,
                "Transfer merkezine giriyor.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.TRANSFER_MERKEZINDE,
                transferKonumu,
                "Transfer merkezinde.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIM_SUBESINE_GIDIYOR,
                varisKonumu,
                "Dağıtım şubesine gidiyor.",
                transferGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIM_SUBESINDE,
                varisKonumu,
                "Dağıtım şubesinde.",
                varisGorevlisi);
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIMDA,
                varisKonumu,
                "Dağıtımda.",
                varisGorevlisi,
                dagitimGorevlisi);
    }

    private static void takipNumarasiCarpismasiVarOlanKargoyuEzmez() {
        Konum konum = testKonumu();
        KargoGorevlisi gorevli = testGorevlisi(konum);
        KargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(
                depo, (gonderici, alici) -> "TK-SABIT");
        Gonderici gonderici = testGondericisi();
        Alici alici = testAlicisi();
        String ilkTakipNo = servis.kargoOlustur(gonderici, alici, gorevli);

        try {
            servis.kargoOlustur(
                    new Gonderici("Başka Gönderici", "5551110001", "Adres"),
                    new Alici("Başka Alıcı", "5551110002", "Adres"),
                    gorevli);
            throw new AssertionError("Var olan takip numarası ikinci kez kabul edildi.");
        } catch (IllegalStateException beklenen) {
            if (depo.tumunuGetir().size() != 1
                    || !gonderici.getAdSoyad().equals(
                            depo.bul(ilkTakipNo).getGonderici().getAdSoyad())) {
                throw new AssertionError("Takip numarası çakışması mevcut kargoyu ezdi.");
            }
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
