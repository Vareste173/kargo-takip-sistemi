package kargo.ui;

import java.awt.Component;
import java.awt.Container;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import javax.swing.JLabel;

import kargo.kargo.BellekKargoDeposu;
import kargo.kargo.Kargo;
import kargo.kargo.KargoDurumu;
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
        if (ayniGonderici == gonderici
                || !"Yeni Gönderici Adresi".equals(ayniGonderici.getAdres())) {
            throw new AssertionError("Kargo için girilen gönderici adresi korunmadı.");
        }

        Gonderici farkliGonderici = kaydedici.gondericiBulVeyaEkle(
                "Farklı İsim",
                " 5551112233 ",
                "Farklı Adres");
        if (farkliGonderici == gonderici
                || !"Farklı İsim".equals(farkliGonderici.getAdSoyad())) {
            throw new AssertionError("Telefon çakışması gönderi bilgisini ezdi.");
        }
        Alici kayitliAlici = kaydedici.aliciBulVeyaEkle(
                "Farklı İsim",
                " 5554445566 ",
                "Farklı Adres");
        if (kayitliAlici == alici
                || !"Farklı İsim".equals(kayitliAlici.getAdSoyad())) {
            throw new AssertionError("Kargo için girilen alıcı bilgisi korunmadı.");
        }
        if (musteriServisi.aliciBul("5554445566").orElse(null) != alici) {
            throw new AssertionError("Telefon çakışması kayıtlı alıcıyı değiştirdi.");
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
                kargoServisi,
                musteriServisi,
                testGorevlisi());
        telefonCakismasiVeAyrikKargoKayitlariTesti();
        terminalPaneliKayitTesti();

        System.out.println("Kargo müşteri kaydı testleri başarılı.");
    }

    private static void telefonCakismasiVeAyrikKargoKayitlariTesti() {
        MusteriServisi musteriServisi = new MusteriServisi(new BellekMusteriDeposu());
        Alici rehberdekiAlici = musteriServisi.aliciEkle(
                "Nisa Sarı", "5559990000", "Battalgazi");
        KargoMusteriKaydedici kaydedici = new KargoMusteriKaydedici(musteriServisi);
        Gonderici gonderici = kaydedici.gondericiBulVeyaEkle(
                "Saliha Sönmezsoy", "5558880000", "Malatya");
        Alici siparisAlicisi = kaydedici.aliciBulVeyaEkle(
                "Rüveyda Sönmezsoy", "5559990000", "Elazığ");

        BellekKargoDeposu kargoDeposu = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(
                kargoDeposu, new HashTakipNoUretici());
        KargoGorevlisi gorevli = testGorevlisi();
        String ilkTakipNo = kargoServisi.kargoOlustur(
                gonderici, siparisAlicisi, "Kitap", gorevli);
        String ikinciTakipNo = kargoServisi.kargoOlustur(
                gonderici, siparisAlicisi, "Elektronik", gorevli);
        kargoServisi.durumVeKonumGuncelle(
                ilkTakipNo,
                KargoDurumu.SUBEDE,
                gorevli.getGorevSubesi(),
                "Kargo şubede.",
                gorevli);

        Kargo ilkKargo = kargoDeposu.bul(ilkTakipNo);
        Kargo ikinciKargo = kargoDeposu.bul(ikinciTakipNo);
        if (ilkTakipNo.equals(ikinciTakipNo)
                || kargoServisi.tumKargalariGetir().size() != 2) {
            throw new AssertionError("Aynı kişiye ait iki gönderi ayrı listelenmedi.");
        }
        if (!"Rüveyda Sönmezsoy".equals(ilkKargo.getAlici().getAdSoyad())
                || !"Rüveyda Sönmezsoy".equals(ikinciKargo.getAlici().getAdSoyad())) {
            throw new AssertionError("Siparişe girilen alıcı adı kargoda korunmadı.");
        }
        if (!"Kitap".equals(ilkKargo.getIcerik())
                || !"Elektronik".equals(ikinciKargo.getIcerik())) {
            throw new AssertionError("Kargo içerikleri birbirinden ayrı saklanmadı.");
        }
        if (musteriServisi.aliciBul("5559990000").orElse(null) != rehberdekiAlici) {
            throw new AssertionError("Kargo oluşturulurken rehberdeki alıcı değiştirildi.");
        }
        List<Kargo> kargoGecmisi = new KargoGecmisiGosterici(kargoServisi)
                .aliciKargolari("5559990000");
        if (kargoGecmisi.size() != 2
                || !kargoGecmisi.stream().anyMatch(k -> k.getTakipNo().equals(ilkTakipNo))
                || !kargoGecmisi.stream().anyMatch(k -> k.getTakipNo().equals(ikinciTakipNo))) {
            throw new AssertionError(
                    "Müşteri kargo geçmişinde iki gönderi de listelenmedi.");
        }
        String akışMetni = bilesenMetniTopla(new KargoAkisKarti(ilkKargo));
        if (!akışMetni.contains("Rüveyda Sönmezsoy")
                || !akışMetni.contains("Malatya")
                || !akışMetni.contains("Elazığ")
                || !akışMetni.contains("→")
                || !akışMetni.contains("↓")
                || !akışMetni.contains("KAYIT_ALINDI")
                || !akışMetni.contains("GÜNCEL AŞAMA")) {
            throw new AssertionError("Kargo aşamaları görsel akışta gösterilmedi.");
        }
    }

    private static String bilesenMetniTopla(Component bilesen) {
        StringBuilder metin = new StringBuilder();
        if (bilesen instanceof JLabel etiket) {
            metin.append(etiket.getText()).append(' ');
        }
        if (bilesen instanceof Container kapsayici) {
            for (Component alt : kapsayici.getComponents()) {
                metin.append(bilesenMetniTopla(alt));
            }
        }
        return metin.toString();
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
                "Dosya",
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