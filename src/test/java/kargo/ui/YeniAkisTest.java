package kargo.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.BellekKargoDeposu;
import kargo.kargo.DosyaKargoDeposu;
import kargo.kargo.Kargo;
import kargo.kargo.KargoDeposu;
import kargo.kargo.KargoDurumu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoOzelligi;
import kargo.kargo.KargoServisi;
import kargo.kargo.Konum;
import kargo.kargo.SubeGorevlisi;
import kargo.musteri.Alici;
import kargo.musteri.DosyaMusteriDeposu;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriDeposu;
import kargo.musteri.MusteriServisi;
import kargo.takip.HashTakipNoUretici;
import kargo.takip.TakipGorunumu;
import kargo.takip.TakipServisi;

public class YeniAkisTest {

    public static void main(String[] args) throws Exception {
        dagitimTeslimVeKaliciDepoTesti();
        gorevliHesapKaliciDepoTesti();
        varsayilanGorevlilerVeEkKayitKalicilikTesti();
        eskiMerkezHesabiIlceyeTasiniyorTesti();
        bellekGorevliAtamaTesti();
        cikisSubesiDogrulamaTesti();
        musteriKaliciDepoTesti();
        System.out.println("Yeni akis testleri basarili.");
    }

    private static void dagitimTeslimVeKaliciDepoTesti() throws Exception {
        Path klasor = Files.createTempDirectory("kts-dagitim-test");
        Path dosya = klasor.resolve("kargolar.dat");
        String malatyaSubesi = TurkiyeSubeleri.merkezSubesiniGetir("Malatya");
        Konum subeKonumu = new Konum(
                "Malatya", TurkiyeSubeleri.ilceyiGetir("Malatya", malatyaSubesi), malatyaSubesi);
        KargoGorevlisi subeGorevlisi = new SubeGorevlisi(
                "Sube Gorevlisi", "5550000001", "S-1", subeKonumu);
        DagitimGorevlisi dagitimGorevlisi = new DagitimGorevlisi(
                "Dagitim Gorevlisi", "5550000002", "D-1", subeKonumu);
        KargoDeposu depo = new DosyaKargoDeposu(dosya);
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        Konum transferKonumu = new Konum("Elazığ", "Merkez", "Elazığ Merkez Şube");
        String takipNo = servis.kargoOlustur(
                new Gonderici("Gonderici", "5550000003", "Gonderici Adresi"),
                new Alici("Alici", "5550000004", "Alici Adresi"),
                "Kırılabilir eşya",
                "Dikkatli taşınmalı.",
                Set.of(KargoOzelligi.KIRILABILIR),
                subeKonumu,
                subeGorevlisi);
        if (depo.bul(takipNo).getTeslimKodu() != null) {
            throw new AssertionError("Kargo olusturulurken teslim kodu uretildi.");
        }
        if (new TakipServisi(depo).takipBilgisiGetir(takipNo).getTeslimKodu() != null) {
            throw new AssertionError("Teslim kodu gonderilmeden musteride gorundu.");
        }
        dagitimaHazirla(
                servis,
                takipNo,
                subeGorevlisi,
                transferKonumu,
                subeKonumu,
                dagitimGorevlisi);
        if (servis.dagitimKargolariGetir(dagitimGorevlisi).size() != 1) {
            throw new AssertionError("Atanan dagitim kargosu listelenmedi.");
        }
        servis.teslimKoduOlustur(takipNo, dagitimGorevlisi);
        TakipGorunumu gorunum = new TakipServisi(depo).takipBilgisiGetir(takipNo);
        String teslimKodu = gorunum.getTeslimKodu();
        if (teslimKodu == null || !teslimKodu.matches("\\d{4}")) {
            throw new AssertionError("Teslim kodu dört haneli degil.");
        }
        servis.teslimKoduOlustur(takipNo, dagitimGorevlisi);
        if (!teslimKodu.equals(
                new TakipServisi(depo).takipBilgisiGetir(takipNo).getTeslimKodu())) {
            throw new AssertionError("Teslim kodu tekrar gonderimde degisti.");
        }

        try {
            String yanlisKod = teslimKodu.equals("9999") ? "9998" : "9999";
            servis.teslimEt(takipNo, yanlisKod, dagitimGorevlisi);
            throw new AssertionError("Yanlis teslim kodu kabul edildi.");
        } catch (IllegalArgumentException beklenen) {
            if (depo.bul(takipNo).getGuncelDurum() != KargoDurumu.DAGITIMDA) {
                throw new AssertionError("Yanlis kodda kargo durumu degisti.");
            }
        }

        servis.teslimEt(takipNo, teslimKodu, dagitimGorevlisi);
        if (depo.bul(takipNo).getGuncelDurum() != KargoDurumu.TESLIM_EDILDI) {
            throw new AssertionError("Dogru kodda teslim gerceklesmedi.");
        }

        KargoDeposu yenidenAcilanDepo = new DosyaKargoDeposu(dosya);
        if (yenidenAcilanDepo.bul(takipNo) == null
                || yenidenAcilanDepo.bul(takipNo).getGuncelDurum()
                    != KargoDurumu.TESLIM_EDILDI) {
            throw new AssertionError("Kargo kalici depodan okunamadi.");
        }
        Kargo kaliciKargo = yenidenAcilanDepo.bul(takipNo);
        if (!"Dikkatli taşınmalı.".equals(kaliciKargo.getAciklama())
                || !kaliciKargo.getOzellikler().contains(
                        KargoOzelligi.KIRILABILIR)
                || !subeKonumu.getSubeAdi().equals(
                        kaliciKargo.getVarisKonumu().getSubeAdi())) {
            throw new AssertionError("Kargo açıklaması, özellikleri veya varış şubesi kayboldu.");
        }

        String teslimEdilemeyenTakipNo = servis.kargoOlustur(
                new Gonderici("Gonderici 2", "5550000005", "Gonderici Adresi 2"),
                new Alici("Alici 2", "5550000006", "Alici Adresi 2"),
                Set.of(),
                subeKonumu,
                subeGorevlisi);
        dagitimaHazirla(
                servis,
                teslimEdilemeyenTakipNo,
                subeGorevlisi,
                transferKonumu,
                subeKonumu,
                dagitimGorevlisi);
        servis.teslimEdilemedi(teslimEdilemeyenTakipNo, dagitimGorevlisi);
        if (depo.bul(teslimEdilemeyenTakipNo).getGuncelDurum()
                != KargoDurumu.SUBEDE) {
            throw new AssertionError("Teslim edilemedi akisinda kargo subeye donmedi.");
        }

        Files.deleteIfExists(dosya);
        Files.deleteIfExists(klasor);
    }

    private static void gorevliHesapKaliciDepoTesti() throws Exception {
        Path klasor = Files.createTempDirectory("kts-hesap-test");
        Path dosya = klasor.resolve("hesaplar.dat");
        GorevliHesapDeposu depo = new DosyaGorevliHesapDeposu(dosya);
        depo.kaydet(new GorevliHesabi(
                "Test Gorevlisi",
                "Merkez",
                GorevliTuru.DAGITIM_GOREVLISI,
                "D-TEST"));

        GorevliHesapDeposu yenidenAcilanDepo = new DosyaGorevliHesapDeposu(dosya);
        if (yenidenAcilanDepo.bul("Test Gorevlisi", "Merkez").isEmpty()) {
            throw new AssertionError("Görevli hesabı kalici depodan okunamadi.");
        }

        Files.deleteIfExists(dosya);
        Files.deleteIfExists(klasor);
    }

    private static void dagitimaHazirla(
            KargoServisi servis,
            String takipNo,
            KargoGorevlisi cikisGorevlisi,
            Konum transferKonumu,
            Konum varisKonumu,
            DagitimGorevlisi dagitimGorevlisi) {
        KargoGorevlisi transferGorevlisi = new SubeGorevlisi(
                "Transfer Görevlisi", "5550000091", "T-1", transferKonumu);
        KargoGorevlisi varisGorevlisi = new SubeGorevlisi(
                "Varış Görevlisi", "5550000092", "V-1", varisKonumu);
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

    private static void bellekGorevliAtamaTesti() {
        if (TurkiyeSubeleri.sehirleriGetir().size() != 81
                || TurkiyeSubeleri.sehirleriGetir().stream().distinct().count() != 81
                || TurkiyeSubeleri.sehirleriGetir().stream()
                        .anyMatch(sehir -> TurkiyeSubeleri.subeleriGetir(sehir).size()
                                < TurkiyeSubeleri.ilceleriGetir(sehir).size())) {
            throw new AssertionError("Her il ve gerçek ilçesi bir şube seçeneği sunmalıdır.");
        }

        if (!TurkiyeSubeleri.subeleriGetir("Malatya")
                        .contains("Malatya Battalgazi Şube")
                || TurkiyeSubeleri.subeleriGetir("Malatya")
                        .contains("Malatya Merkez Şube")
                || !TurkiyeSubeleri.varisSubesiniBul("Malatya", "Battalgazi")
                        .equals("Malatya Battalgazi Şube")) {
            throw new AssertionError("Malatya şube seçenekleri gerçek ilçelerle eşleşmelidir.");
        }

        BellekGorevliHesapDeposu gorevliDeposu = new BellekGorevliHesapDeposu();
        String merkezSubesi = TurkiyeSubeleri.merkezSubesiniGetir("Malatya");
        GorevliHesabi subeGorevlisi = new GorevliHesabi(
                "Şube Görevlisi",
                "Malatya",
                "Merkez",
                merkezSubesi,
                GorevliTuru.SUBE_GOREVLISI,
                "S-MAL-1");
        GorevliHesabi ilkDagitimGorevlisi = new GorevliHesabi(
                "Dağıtım Görevlisi 1",
                "Malatya",
                "Merkez",
                merkezSubesi,
                GorevliTuru.DAGITIM_GOREVLISI,
                "D-MAL-1");
        GorevliHesabi ikinciDagitimGorevlisi = new GorevliHesabi(
                "Dağıtım Görevlisi 2",
                "Malatya",
                "Merkez",
                merkezSubesi,
                GorevliTuru.DAGITIM_GOREVLISI,
                "D-MAL-2");
        gorevliDeposu.kaydet(subeGorevlisi);
        gorevliDeposu.kaydet(ilkDagitimGorevlisi);
        gorevliDeposu.kaydet(ikinciDagitimGorevlisi);

        if (gorevliDeposu.gorevlileriGetir(
                "Malatya", merkezSubesi, GorevliTuru.DAGITIM_GOREVLISI).size() != 2) {
            throw new AssertionError("Şube içindeki tüm dağıtım görevlileri listelenmelidir.");
        }

        Konum konum = new Konum("Malatya", "Merkez", merkezSubesi);
        KargoGorevlisi subeGorevlisiNesnesi = new SubeGorevlisi(
                subeGorevlisi.getAdSoyad(), "0000000000", subeGorevlisi.getSicilNo(), konum);
        DagitimGorevlisi atananGorevli = new DagitimGorevlisi(
                ilkDagitimGorevlisi.getAdSoyad(),
                "0000000000",
                ilkDagitimGorevlisi.getSicilNo(),
                konum);
        DagitimGorevlisi digerGorevli = new DagitimGorevlisi(
                ikinciDagitimGorevlisi.getAdSoyad(),
                "0000000000",
                ikinciDagitimGorevlisi.getSicilNo(),
                konum);
        BellekKargoDeposu kargoDeposu = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(kargoDeposu, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                new Gonderici("Gönderici", "5550000001", "Adres"),
                new Alici("Alıcı", "5550000002", "Adres"),
                Set.of(),
                konum,
                subeGorevlisiNesnesi);
        dagitimaHazirla(
                servis,
                takipNo,
                subeGorevlisiNesnesi,
                new Konum("Afyonkarahisar", "Merkez", "Afyonkarahisar Merkez Şube"),
                konum,
                atananGorevli);

        if (servis.dagitimKargolariGetir(atananGorevli).size() != 1
                || !servis.dagitimKargolariGetir(digerGorevli).isEmpty()) {
            throw new AssertionError("Dağıtım kargosunu yalnızca atanan görevli görmelidir.");
        }
        if (!ilkDagitimGorevlisi.getSicilNo().equals(
                kargoDeposu.bul(takipNo).getDagitimGorevlisiSicilNo())) {
            throw new AssertionError("Atanan dağıtım görevlisi kargoda saklanmadı.");
        }
    }

    private static void cikisSubesiDogrulamaTesti() {
        Konum afyonMerkez = new Konum(
                "Afyonkarahisar",
                TurkiyeSubeleri.ilceyiGetir(
                        "Afyonkarahisar", TurkiyeSubeleri.merkezSubesiniGetir("Afyonkarahisar")),
                TurkiyeSubeleri.merkezSubesiniGetir("Afyonkarahisar"));
        TurkiyeSubeleri.cikisSubesiniDogrula("Afyonkarahisar", "Merkez", afyonMerkez);
        try {
            TurkiyeSubeleri.cikisSubesiniDogrula("Malatya", "Battalgazi", afyonMerkez);
            throw new AssertionError("Afyon görevlisi Malatya çıkışlı kargo oluşturabildi.");
        } catch (IllegalArgumentException beklenen) {
            if (!beklenen.getMessage().contains("Malatya")) {
                throw new AssertionError("Şube uyuşmazlığı uyarısı açıklayıcı değil.");
            }
        }
    }

    private static void eskiMerkezHesabiIlceyeTasiniyorTesti() throws Exception {
        Path klasor = Files.createTempDirectory("kts-eski-merkez-hesap-test");
        Path dosya = klasor.resolve("gorevliler.dat");
        DosyaGorevliHesapDeposu eskiDepo = new DosyaGorevliHesapDeposu(dosya);
        eskiDepo.kaydet(new GorevliHesabi(
                "Eski Malatya Görevlisi",
                "Malatya",
                "Merkez",
                "Malatya Merkez Şube",
                GorevliTuru.SUBE_GOREVLISI,
                "LEGACY-MALATYA"));

        GorevliHesapDeposu guncelDepo = new DosyaGorevliHesapDeposu(dosya);
        GorevliHesabi guncel = guncelDepo.bul(
                "Eski Malatya Görevlisi", "Malatya", "Malatya Battalgazi Şube")
                .orElseThrow(() -> new AssertionError("Eski Malatya hesabı taşınmadı."));
        if (!"Battalgazi".equals(guncel.getIlce())
                || guncelDepo.bul(
                        "Eski Malatya Görevlisi", "Malatya Merkez Şube").isPresent()) {
            throw new AssertionError("Eski merkez hesabı gerçek ilçeyle eşleştirilmedi.");
        }

        Files.deleteIfExists(dosya);
        Files.deleteIfExists(klasor);
    }

    private static void varsayilanGorevlilerVeEkKayitKalicilikTesti() throws Exception {
        Path klasor = Files.createTempDirectory("kts-varsayilan-gorevli-test");
        Path dosya = klasor.resolve("gorevliler.dat");
        GorevliHesapDeposu depo = VarsayilanGorevliler.kaliciDepoyuHazirla(dosya);
        String afyonSubesi = TurkiyeSubeleri.merkezSubesiniGetir("Afyonkarahisar");
        String malatyaSubesi = TurkiyeSubeleri.merkezSubesiniGetir("Malatya");
        String konyaSubesi = TurkiyeSubeleri.merkezSubesiniGetir("Konya");
        var afyonDagitimGorevlileri = depo.gorevlileriGetir(
                "Afyonkarahisar", afyonSubesi, GorevliTuru.DAGITIM_GOREVLISI);

        if (afyonDagitimGorevlileri.size() != 2
                || afyonDagitimGorevlileri.stream()
                        .noneMatch(hesap -> hesap.getAdSoyad().equals("Nur Çelik"))
                || afyonDagitimGorevlileri.stream()
                        .noneMatch(hesap -> hesap.getAdSoyad().equals("Saliha Sönmez"))
                || depo.bul("Hayrunnisa Sarı", "Afyonkarahisar", afyonSubesi).isEmpty()
                || depo.bul("Medine Enser", "Malatya", malatyaSubesi).isEmpty()
                || depo.bul("İrem Çelik", "Malatya", malatyaSubesi).isEmpty()
                || depo.bul("Salih K", "Konya", konyaSubesi).isEmpty()
                || depo.bul("Selim", "Konya", konyaSubesi).isEmpty()) {
            throw new AssertionError("Başlangıç görevli listesi doğru yüklenmedi.");
        }

        GorevliHesabi yeniGorevli = new GorevliHesabi(
                "Yeni Görevli",
                "Konya",
                "Merkez",
                konyaSubesi,
                GorevliTuru.DAGITIM_GOREVLISI,
                "D-NEW");
        depo.kaydet(yeniGorevli);
        GorevliHesapDeposu yenidenAcilanDepo = new DosyaGorevliHesapDeposu(dosya);
        if (yenidenAcilanDepo.bul(
                "Yeni Görevli", "Konya", konyaSubesi).isEmpty()) {
            throw new AssertionError("Yeni görevli hesabı uygulama kapanınca silindi.");
        }

        Files.deleteIfExists(dosya);
        Files.deleteIfExists(klasor);
    }

    private static void musteriKaliciDepoTesti() throws Exception {
        Path klasor = Files.createTempDirectory("kts-musteri-test");
        Path dosya = klasor.resolve("musteriler.dat");
        MusteriDeposu depo = new DosyaMusteriDeposu(dosya);
        MusteriServisi servis = new MusteriServisi(depo);
        servis.gondericiEkle("Gonderici", "5550000010", "Gonderici Adresi");
        servis.aliciEkle("Alici", "5550000011", "Alici Adresi");

        MusteriDeposu yenidenAcilanDepo = new DosyaMusteriDeposu(dosya);
        if (yenidenAcilanDepo.gondericiBul("5550000010").isEmpty()
                || yenidenAcilanDepo.aliciBul("5550000011").isEmpty()) {
            throw new AssertionError("Müşteri kayıtları kalici depodan okunamadi.");
        }

        Files.deleteIfExists(dosya);
        Files.deleteIfExists(klasor);
    }
}
