package kargo.ui;

import java.nio.file.Files;
import java.nio.file.Path;

import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.DosyaKargoDeposu;
import kargo.kargo.Kargo;
import kargo.kargo.KargoDeposu;
import kargo.kargo.KargoDurumu;
import kargo.kargo.KargoGorevlisi;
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
        musteriKaliciDepoTesti();
        System.out.println("Yeni akis testleri basarili.");
    }

    private static void dagitimTeslimVeKaliciDepoTesti() throws Exception {
        Path klasor = Files.createTempDirectory("kts-dagitim-test");
        Path dosya = klasor.resolve("kargolar.dat");
        Konum subeKonumu = new Konum("Ankara", "Cankaya", "Merkez");
        KargoGorevlisi subeGorevlisi = new SubeGorevlisi(
                "Sube Gorevlisi", "5550000001", "S-1", subeKonumu);
        KargoGorevlisi dagitimGorevlisi = new DagitimGorevlisi(
                "Dagitim Gorevlisi", "5550000002", "D-1", subeKonumu);
        KargoDeposu depo = new DosyaKargoDeposu(dosya);
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        String takipNo = servis.kargoOlustur(
                new Gonderici("Gonderici", "5550000003", "Gonderici Adresi"),
                new Alici("Alici", "5550000004", "Alici Adresi"),
                subeGorevlisi);
        if (depo.bul(takipNo).getTeslimKodu() != null) {
            throw new AssertionError("Kargo olusturulurken teslim kodu uretildi.");
        }
        if (new TakipServisi(depo).takipBilgisiGetir(takipNo).getTeslimKodu() != null) {
            throw new AssertionError("Teslim kodu gonderilmeden musteride gorundu.");
        }
        servis.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.DAGITIMDA,
                new Konum("Malatya", "Merkez", "Malatya Merkez Şube"),
                "Dagitim atandi.",
                subeGorevlisi);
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

        String teslimEdilemeyenTakipNo = servis.kargoOlustur(
                new Gonderici("Gonderici 2", "5550000005", "Gonderici Adresi 2"),
                new Alici("Alici 2", "5550000006", "Alici Adresi 2"),
                subeGorevlisi);
        servis.durumVeKonumGuncelle(
                teslimEdilemeyenTakipNo,
                KargoDurumu.DAGITIMDA,
                subeKonumu,
                "Dagitim atandi.",
                subeGorevlisi);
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
