package kargo.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.Scanner;

import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JTable;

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
import kargo.takip.TakipServisi;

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
            throw new AssertionError("Aynı telefonlu alıcı müşteri deposuna kaydedilemedi.");
        }
        try {
            KargoMusteriKaydedici.telefonlarAyniKontrolEt(
                    " 5551112233 ",
                    "5551112233");
            throw new AssertionError("Aynı telefon numarası kabul edildi.");
        } catch (IllegalArgumentException e) {
            if (!"Gönderici ve alıcı telefon numarası aynı olamaz."
                    .equals(e.getMessage())) {
                throw new AssertionError("Aynı telefon hatası beklenen mesajı vermedi.");
            }
        }

        Konum konum = new Konum("Ankara", "Çankaya", "Merkez");
        KargoGorevlisi gorevli = new SubeGorevlisi(
                "Test Görevli",
                "5557778899",
                "G-1",
                konum);
        BellekKargoDeposu kargoDeposu = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(kargoDeposu, new HashTakipNoUretici());
        try {
            kargoServisi.kargoOlustur(
                    gonderici,
                    ayniTelefonluAlici,
                    gorevli);
            throw new AssertionError("Aynı telefonlu gönderici ve alıcıyla kargo oluşturuldu.");
        } catch (IllegalArgumentException e) {
            if (!"Gönderici ve alıcı telefon numarası aynı olamaz."
                    .equals(e.getMessage())) {
                throw new AssertionError("Kargo oluşturma hatası beklenen mesajı vermedi.");
            }
        }
        if (!kargoServisi.tumKargalariGetir().isEmpty()) {
            throw new AssertionError("Aynı telefonlu gönderici ve alıcıyla kargo kaydedildi.");
        }
        String takipNo = kargoServisi.kargoOlustur(gonderici, alici, gorevli);
        Kargo kargo = kargoDeposu.bul(takipNo);
        if (kargo == null || kargo.getGonderici() != gonderici || kargo.getAlici() != alici) {
            throw new AssertionError("Kargo kayıtlı müşteri nesnelerini kullanmadı.");
        }

        KargoPaneli panel = new KargoPaneli(
                kargoServisi,
                kargoServisi,
                musteriServisi,
                testGorevlisi());
        String formMetni = bilesenMetniTopla(panel);
        if (formMetni.contains("Gönderici adres:")
                || formMetni.contains("Alıcı adres:")
                || formMetni.contains("Kargo içeriği:")
                || formMetni.contains("Kargo açıklaması:")) {
            throw new AssertionError("Kargo formunda kaldırılması istenen alanlar hâlâ görünüyor.");
        }
        takipKodunuPanoyaKopyalamaTesti();
        takipEkraniKartAkisiTesti();
        musteriTelefonuylaGonderilenVeAlinanKargolarTesti();
        hedefIlSecimiSubeleriFiltrelerTesti();
        telefonCakismasiVeAyrikKargoKayitlariTesti();
        subeBazliKargoKayitListesiTesti();
        terminalPaneliKayitTesti();
        terminalSevkHedefiTesti();

        System.out.println("Kargo müşteri kaydı testleri başarılı.");
    }

    private static void takipKodunuPanoyaKopyalamaTesti() {
        Clipboard pano = new Clipboard("test-panosu");
        String beklenen = "TK-1234567890";
        KargoPaneli.panoyaKopyala(pano, beklenen);
        try {
            String kopyalanan = (String) pano.getContents(null)
                    .getTransferData(DataFlavor.stringFlavor);
            if (!beklenen.equals(kopyalanan)) {
                throw new AssertionError("Takip kodu panoda beklenen değer değil.");
            }

        } catch (UnsupportedFlavorException | IOException e) {
            throw new AssertionError("Takip kodu panodan okunamadı.", e);
        }
    }

    private static void takipEkraniKartAkisiTesti() {
        BellekKargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        KargoGorevlisi gorevli = testGorevlisi();
        String takipNo = servis.kargoOlustur(
                new Gonderici("Kart Göndericisi", "5557770001", "Ankara"),
                new Alici("Kart Alıcısı", "5557770002", "Malatya"),
                gorevli);
        TakipPaneliSwing panel = new TakipPaneliSwing(new TakipServisi(depo));
        JTextField takipAlani = bilesenBul(panel, JTextField.class);
        JButton sorgula = bilesenBul(panel, JButton.class);
        takipAlani.setText(takipNo);
        sorgula.doClick();

        String gorunum = bilesenMetniTopla(panel);
        if (!gorunum.contains("Şubede")
                || !gorunum.contains("Güncel aşama")
                || !gorunum.contains("Kart Göndericisi")
                || !gorunum.contains("Kart Alıcısı")
                || !gorunum.contains("GÖNDERİCİ")
                || !gorunum.contains("ALICI")) {
            throw new AssertionError(
                    "Takip kodu sorgusu gönderici, alıcı ve aşama akışını göstermedi.");
        }
    }

    private static void musteriTelefonuylaGonderilenVeAlinanKargolarTesti() {
        String musteriTelefonu = "5557001234";
        BellekKargoDeposu depo = new BellekKargoDeposu();
        KargoServisi servis = new KargoServisi(depo, new HashTakipNoUretici());
        KargoGorevlisi gorevli = testGorevlisi();
        String gonderdigi = servis.kargoOlustur(
                new Gonderici("Telefon Araması Müşterisi", musteriTelefonu, "Ankara"),
                new Alici("Alıcı Bir", "5557001235", "İzmir"),
                gorevli);
        String aldigi = servis.kargoOlustur(
                new Gonderici("Gönderici İki", "5557001236", "Bursa"),
                new Alici("Telefon Araması Müşterisi", musteriTelefonu, "Konya"),
                gorevli);
        depo.bul(gonderdigi).teslimKoduAta("1357");
        MusteriPaneliSwing panel = new MusteriPaneliSwing(
                new MusteriServisi(new BellekMusteriDeposu()), servis);
        JTextField telefon = bilesenBul(panel, JTextField.class);
        JButton ara = bilesenBul(panel, JButton.class);
        telefon.setText(musteriTelefonu);
        ara.doClick();

        String gorunum = bilesenMetniTopla(panel);
        if (!gorunum.contains("Gönderdiği kargolar (1)")
                || !gorunum.contains("Aldığı kargolar (1)")
                || gorunum.contains(gonderdigi)
                || gorunum.contains(aldigi)
                || gorunum.contains("Telefon Araması Müşterisi")) {
            throw new AssertionError(
                    "Telefon araması başlangıçta yalnızca gönderi kategorilerini göstermedi.");
        }

        bilesenButonuBul(panel, "Gönderdiği kargolar (1)").doClick();
        String kargoListesi = bilesenMetniTopla(panel);
        if (!kargoListesi.contains(gonderdigi)
                || !kargoListesi.contains("Telefon Araması Müşterisi")
                || !kargoListesi.contains("Alıcı Bir")
                || kargoListesi.contains("Kargo aşamaları")) {
            throw new AssertionError(
                    "Gönderi listesi yalnızca takip kodu ve gönderici/alıcı özetini göstermedi.");
        }

        bilesenButonuBul(panel, gonderdigi).doClick();
        String kargoDetayi = bilesenMetniTopla(panel);
        int teslimKoduSira = kargoDetayi.indexOf("Teslim kodu: 1357");
        int asamalarSira = kargoDetayi.indexOf("Kargo aşamaları");
        if (!kargoDetayi.contains("Şubede")
                || teslimKoduSira < kargoDetayi.indexOf("Telefon Araması Müşterisi")
                || asamalarSira <= teslimKoduSira) {
            throw new AssertionError(
                    "Kargo detayında teslim kodu aşama şemasından önce gösterilmedi.");
        }
    }

    private static void hedefIlSecimiSubeleriFiltrelerTesti() {
        KargoServisi servis = new KargoServisi(
                new BellekKargoDeposu(), new HashTakipNoUretici());
        KargoPaneli panel = new KargoPaneli(
                servis,
                servis,
                new MusteriServisi(new BellekMusteriDeposu()),
                testGorevlisi());
        JComboBox<?> sehir = (JComboBox<?>) bilesenIsmineGore(panel, "hedef-sehir");
        JComboBox<?> sube = (JComboBox<?>) bilesenIsmineGore(panel, "hedef-sube");

        sehir.setSelectedItem("Malatya");
        if (!comboSecenekVarMi(sube, "Battalgazi Şube")
                || comboSecenekVarMi(sube, "Selçuklu Şube")) {
            throw new AssertionError("Hedef şubeler seçilen ile göre filtrelenmedi.");
        }
        sehir.setSelectedItem("Konya");
        if (!comboSecenekVarMi(sube, "Selçuklu Şube")
                || comboSecenekVarMi(sube, "Battalgazi Şube")) {
            throw new AssertionError("İl değişince hedef şube seçenekleri yenilenmedi.");
        }
    }

    private static boolean comboSecenekVarMi(JComboBox<?> combo, String aranan) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (aranan.equals(combo.getItemAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static Component bilesenIsmineGore(Component kapsayici, String ad) {
        if (ad.equals(kapsayici.getName())) {
            return kapsayici;
        }
        if (kapsayici instanceof Container container) {
            for (Component alt : container.getComponents()) {
                Component bulunan = bilesenIsmineGore(alt, ad);
                if (bulunan != null) {
                    return bulunan;
                }
            }
        }
        return null;
    }

    private static JButton bilesenButonuBul(Component kapsayici, String metin) {
        JButton bulunan = bilesenButonuAra(kapsayici, metin);
        if (bulunan == null) {
            throw new AssertionError("Arayüz düğmesi bulunamadı: " + metin);
        }
        return bulunan;
    }

    private static JButton bilesenButonuAra(Component kapsayici, String metin) {
        if (kapsayici instanceof JButton buton
                && buton.getText() != null
                && buton.getText().contains(metin)) {
            return buton;
        }
        if (kapsayici instanceof Container container) {
            for (Component alt : container.getComponents()) {
                JButton bulunan = bilesenButonuAra(alt, metin);
                if (bulunan != null) {
                    return bulunan;
                }
            }
        }
        return null;
    }

    private static <T extends Component> T bilesenBul(Component kapsayici, Class<T> tur) {
        if (tur.isInstance(kapsayici)) {
            return tur.cast(kapsayici);
        }
        if (kapsayici instanceof Container container) {
            for (Component alt : container.getComponents()) {
                T bulunan = bilesenBul(alt, tur);
                if (bulunan != null) {
                    return bulunan;
                }
            }
        }
        return null;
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
        Konum transferKonumu = new Konum("Elazığ", "Merkez", "Elazığ Merkez Şube");
        kargoServisi.durumVeKonumGuncelle(
                ilkTakipNo,
                KargoDurumu.SUBEDEN_CIKTI,
                transferKonumu,
                "Şubeden çıktı.",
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
                || !akışMetni.contains("Şubeden çıktı")
                || !akışMetni.contains("GÜNCEL AŞAMA")) {
            throw new AssertionError("Kargo aşamaları görsel akışta gösterilmedi.");
        }
    }

    private static void subeBazliKargoKayitListesiTesti() {
        BellekKargoDeposu kargoDeposu = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(
                kargoDeposu, new HashTakipNoUretici());
        KargoGorevlisi altindagGorevlisi = new SubeGorevlisi(
                "Altındağ Görevlisi",
                "5551110001",
                "ALTINDAG-1",
                new Konum("Ankara", "Altındağ", "Ankara Altındağ Şube"));
        KargoGorevlisi cayankayaGorevlisi = new SubeGorevlisi(
                "Çankaya Görevlisi",
                "5551110002",
                "CANKAYA-1",
                new Konum("Ankara", "Çankaya", "Ankara Çankaya Şube"));

        String takipNo = kargoServisi.kargoOlustur(
                new Gonderici("Şube Test Gönderici", "5551110003", "Ankara"),
                new Alici("Şube Test Alıcı", "5551110004", "Ankara"),
                altindagGorevlisi);

        JTable altindagTablosu = bilesenBul(
                new KargoKayitPaneli(kargoServisi, altindagGorevlisi),
                JTable.class);
        JTable cayankayaTablosu = bilesenBul(
                new KargoKayitPaneli(kargoServisi, cayankayaGorevlisi),
                JTable.class);
        if (altindagTablosu.getRowCount() != 1
                || cayankayaTablosu.getRowCount() != 0) {
            throw new AssertionError(
                    "Kargo kaydı yalnızca güncel şube görevlisine gösterilmedi.");
        }

        kargoServisi.durumVeKonumGuncelle(
                takipNo,
                KargoDurumu.SUBEDEN_CIKTI,
                cayankayaGorevlisi.getGorevSubesi(),
                "Çankaya şubesine sevk edildi.",
                altindagGorevlisi);

        altindagTablosu = bilesenBul(
                new KargoKayitPaneli(kargoServisi, altindagGorevlisi),
                JTable.class);
        cayankayaTablosu = bilesenBul(
                new KargoKayitPaneli(kargoServisi, cayankayaGorevlisi),
                JTable.class);
        if (altindagTablosu.getRowCount() != 0
                || cayankayaTablosu.getRowCount() != 1) {
            throw new AssertionError(
                    "Sevk edilen kargo eski şube ekranından çıkıp yeni şube ekranında görünmedi.");
        }
    }

    private static String bilesenMetniTopla(Component bilesen) {
        StringBuilder metin = new StringBuilder();
        if (bilesen instanceof JLabel etiket) {
            metin.append(etiket.getText()).append(' ');
        }
        if (bilesen instanceof AbstractButton buton) {
            metin.append(buton.getText()).append(' ');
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
        String ankaraSubesi = TurkiyeSubeleri.merkezSubesiniGetir("Ankara");
        Konum konum = new Konum(
                "Ankara", TurkiyeSubeleri.ilceyiGetir("Ankara", ankaraSubesi), ankaraSubesi);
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
                Integer.toString(TurkiyeSubeleri.sehirleriGetir().indexOf("Ankara") + 1),
                Integer.toString(TurkiyeSubeleri.ilceleriGetir("Ankara").indexOf(
                        TurkiyeSubeleri.ilceyiGetir("Ankara", ankaraSubesi))
                        + 1),
                "Terminal Alıcı",
                "5551110002",
                Integer.toString(TurkiyeSubeleri.sehirleriGetir().indexOf("Ankara") + 1),
                "1",
                "0",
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

    private static void terminalSevkHedefiTesti() {
        Konum cikisKonumu = testGorevlisi().getGorevSubesi();
        String malatyaSubesi = TurkiyeSubeleri.merkezSubesiniGetir("Malatya");
        Konum varisKonumu = new Konum(
                "Malatya", TurkiyeSubeleri.ilceyiGetir("Malatya", malatyaSubesi), malatyaSubesi);
        BellekKargoDeposu kargoDeposu = new BellekKargoDeposu();
        KargoServisi kargoServisi = new KargoServisi(
                kargoDeposu, new HashTakipNoUretici());
        KargoGorevlisi gorevli = testGorevlisi();
        String takipNo = kargoServisi.kargoOlustur(
                new Gonderici("Sevk Göndericisi", "5556660001", "Ankara"),
                new Alici("Sevk Alıcısı", "5556660002", "Malatya"),
                Set.of(),
                varisKonumu,
                gorevli);
        String girdiler = String.join(
                System.lineSeparator(),
                "2",
                takipNo,
                "1",
                Integer.toString(TurkiyeSubeleri.sehirleriGetir().indexOf("Elazığ") + 1),
                Integer.toString(TurkiyeSubeleri.ilceleriGetir("Elazığ").indexOf("Merkez") + 1),
                "0",
                "");
        KargoPaneliTerminal panel = new KargoPaneliTerminal(
                new Scanner(girdiler),
                kargoServisi,
                new MusteriServisi(new BellekMusteriDeposu()),
                gorevli);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            panel.calistir();
        } finally {
            System.setOut(originalOut);
        }
        Kargo kargo = kargoDeposu.bul(takipNo);
        if (kargo.getGuncelDurum() != KargoDurumu.SUBEDEN_CIKTI
                || !kargo.getGuncelKonum().getIlce().equals("Merkez")) {
            throw new AssertionError("Terminal sevk hedefini konum kaydına işlemedi.");
        }
    }

    private static KargoGorevlisi testGorevlisi() {
        return new SubeGorevlisi(
                "Test Görevli",
                "5557778899",
                "G-1",
                new Konum(
                        "Ankara",
                        TurkiyeSubeleri.ilceyiGetir(
                                "Ankara", TurkiyeSubeleri.merkezSubesiniGetir("Ankara")),
                        TurkiyeSubeleri.merkezSubesiniGetir("Ankara")));
    }
}