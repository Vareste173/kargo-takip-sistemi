package kargo.ui;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import kargo.kargo.BellekKargoDeposu;
import kargo.kargo.Kargo;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoServisi;
import kargo.kargo.SubeGorevlisi;
import kargo.kargo.Konum;
import kargo.musteri.Alici;
import kargo.musteri.BellekMusteriDeposu;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriServisi;
import kargo.takip.HashTakipNoUretici;

public class KargoMusteriKaydediciTest {

    public static void main(String[] args) {
        BellekMusteriDeposu musteriDeposu = new BellekMusteriDeposu();
        MusteriServisi musteriServisi = new MusteriServisi(musteriDeposu);
        KargoMusteriKaydedici kaydedici = new KargoMusteriKaydedici(musteriServisi);

        Gonderici gonderici = kaydedici.gondericiBulVeyaEkle(
                "Test Gönderici",
                "5551112233",
                "Gönderici Adresi");
        Alici alici = kaydedici.aliciBulVeyaEkle(
                "Test Alıcı",
                "5554445566",
                "Alıcı Adresi");

        if (musteriServisi.gondericiBul("5551112233").orElse(null) != gonderici) {
            throw new AssertionError("Gönderici müşteri deposuna kaydedilmedi.");
        }
        if (musteriServisi.aliciBul("5554445566").orElse(null) != alici) {
            throw new AssertionError("Alıcı müşteri deposuna kaydedilmedi.");
        }

        Gonderici ayniGonderici = kaydedici.gondericiBulVeyaEkle(
                "  Test Gönderici  ",
                " 5551112233 ",
                "Yeni Gönderici Adresi");
        if (ayniGonderici != gonderici) {
            throw new AssertionError("Aynı isim ve telefonlu gönderici yeniden kullanılamadı.");
        }

        try {
            kaydedici.gondericiBulVeyaEkle(
                    "Farklı İsim",
                    " 5551112233 ",
                    "Farklı Adres");
            throw new AssertionError("Aynı telefonlu ikinci gönderici kabul edildi.");
        } catch (IllegalArgumentException ex) {
            if (!"Bu telefon numarası farklı bir göndericiyle kayıtlı."
                    .equals(ex.getMessage())) {
                throw new AssertionError("Gönderici telefon uyarısı beklenenden farklı.");
            }
        }
        Alici kayitliAlici = kaydedici.aliciBulVeyaEkle(
                "Farklı İsim",
                " 5554445566 ",
                "Farklı Adres");
        if (kayitliAlici != alici) {
            throw new AssertionError("Kayıtlı alıcı telefonla yeniden kullanılmadı.");
        }

        Alici ayniTelefonluAlici = kaydedici.aliciBulVeyaEkle(
                "Aynı Telefonlu Alıcı",
                "5551112233",
                "Aynı Telefonlu Alıcı Adresi");
        if (ayniTelefonluAlici == null
                || musteriServisi.aliciBul("5551112233").orElse(null)
                        != ayniTelefonluAlici) {
            throw new AssertionError("Gönderici ve alıcı aynı telefonu kullanamadı.");
        }

        Konum konum = new Konum("Ankara", "Çankaya", "Merkez");
        KargoGorevlisi gorevli = new SubeGorevlisi(
                "Test Görevli",
                "5557778899",
                "G-1",
                konum);
        BellekKargoDeposu kargoDeposu = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(kargoDeposu, new HashTakipNoUretici());
        String takipNo = kargoServisi.kargoOlustur(gonderici, alici, gorevli);
        Kargo kargo = kargoDeposu.bul(takipNo);
        if (kargo == null || kargo.getGonderici() != gonderici || kargo.getAlici() != alici) {
            throw new AssertionError("Kargo kayıtlı müşteri nesnelerini kullanmadı.");
        }

        new KargoPaneli(
                kargoServisi,
                musteriServisi,
                testGorevlisi());
        terminalPaneliKayitTesti();

        System.out.println("Kargo müşteri kaydı testleri başarılı.");
    }

    private static void terminalPaneliKayitTesti() {
        BellekMusteriDeposu musteriDeposu = new BellekMusteriDeposu();
        MusteriServisi musteriServisi = new MusteriServisi(musteriDeposu);
        BellekKargoDeposu kargoDeposu = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(
                kargoDeposu,
                new HashTakipNoUretici());
        Konum konum = new Konum("Ankara", "Çankaya", "Merkez");
        KargoGorevlisi gorevli = new SubeGorevlisi(
                "Test Görevli",
                "5557778899",
                "G-2",
                konum);
        String terminalGirdisi = String.join(
                System.lineSeparator(),
                "1",
                "Terminal Gönderici",
                "5551110001",
                "Gönderici Adresi",
                "Terminal Alıcı",
                "5551110002",
                "Alıcı Adresi",
                "0",
                "");
        KargoPaneliTerminal panel = new KargoPaneliTerminal(
                new Scanner(terminalGirdisi),
                kargoServisi,
                musteriServisi,
                gorevli);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            panel.calistir();
        } finally {
            System.setOut(originalOut);
        }

        if (musteriServisi.gondericiBul("5551110001").isEmpty()
                || musteriServisi.aliciBul("5551110002").isEmpty()) {
            throw new AssertionError("Terminal paneli müşterileri müşteri servisine kaydetmedi.");
        }
        String metin = output.toString(StandardCharsets.UTF_8);
        String takipNoEtiketi = "Takip numarası: ";
        int takipNoBaslangici = metin.indexOf(takipNoEtiketi);
        if (takipNoBaslangici < 0) {
            throw new AssertionError("Terminal paneli takip numarasını göstermedi.");
        }
        int takipNoSatirSonu = metin.indexOf(System.lineSeparator(), takipNoBaslangici);
        String takipNo = metin.substring(
                takipNoBaslangici + takipNoEtiketi.length(),
                takipNoSatirSonu < 0 ? metin.length() : takipNoSatirSonu).trim();
        if (kargoDeposu.bul(takipNo) == null) {
            throw new AssertionError("Terminal paneli kargoyu oluşturmadı.");
        }
    }

    private static KargoGorevlisi testGorevlisi() {
        return new SubeGorevlisi(
                "Test Görevli",
                "5557778899",
                "G-1",
                new Konum("Ankara", "Çankaya", "Merkez"));
    }
}