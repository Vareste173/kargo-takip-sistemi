package kargo.ui;
import java.util.Scanner;
import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoDurumu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoYonetilebilir;
import kargo.kargo.Konum;
import kargo.kargo.TeslimEdilmisKargoException;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriYonetilebilir;

public class KargoPaneliTerminal {

    private final Scanner scanner;
    private final KargoYonetilebilir kargoYonetimi;
    private final KargoMusteriKaydedici musteriKaydedici;
    private final KargoGorevlisi gorevli;

    public KargoPaneliTerminal(
            Scanner scanner,
            KargoYonetilebilir kargoYonetimi,
            MusteriYonetilebilir musteriYonetimi,
            KargoGorevlisi gorevli) {
        if (scanner == null) {
            throw new IllegalArgumentException("Okuyucu boş olamaz.");
        }
        if (kargoYonetimi == null) {
            throw new IllegalArgumentException("Kargo yönetimi boş olamaz.");
        }
        if (musteriYonetimi == null) {
            throw new IllegalArgumentException("Müşteri yönetimi boş olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        this.scanner = scanner;
        this.kargoYonetimi = kargoYonetimi;
        this.musteriKaydedici = new KargoMusteriKaydedici(musteriYonetimi);
        this.gorevli = gorevli;
    }

    public void calistir() {
        while (true) {
            System.out.println("--- Kargo İşlemleri ---");
            System.out.println("1. Kargo oluştur");
            System.out.println("2. Durum ve konum güncelle");
            System.out.println("0. Geri");
            System.out.print("Seçiminiz: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            switch (scanner.nextLine().trim()) {
                case "1" -> kargoOlustur();
                case "2" -> durumVeKonumGuncelle();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Geçersiz seçim.");
            }
            System.out.println();
        }
    }

    private void kargoOlustur() {
        try {
            Gonderici gonderici = musteriKaydedici.gondericiBulVeyaEkle(
                    oku("Gönderici ad soyad: "),
                    oku("Gönderici telefon: "),
                    oku("Gönderici adres: "));
            Alici alici = musteriKaydedici.aliciBulVeyaEkle(
                    oku("Alıcı ad soyad: "),
                    oku("Alıcı telefon: "),
                    oku("Alıcı adres: "));
            String icerik = oku("Kargo içeriği: ");

            String takipNo = kargoYonetimi.kargoOlustur(
                    gonderici, alici, icerik, gorevli);
            System.out.println("Kargo oluşturuldu.");
            System.out.println("Takip numarası: " + takipNo);
            System.out.println("Teslim kodu dağıtım görevlisi tarafından gönderilecek.");
        } catch (RuntimeException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private void durumVeKonumGuncelle() {
        try {
            String takipNo = oku("Takip numarası: ");
            KargoDurumu yeniDurum = durumOku();
            Konum yeniKonum = new Konum(
                    oku("Şehir: "),
                    oku("İlçe: "),
                    gorevli.getGorevSubesi().getSubeAdi());
            System.out.println("Şube: " + gorevli.getGorevSubesi().getSubeAdi());
            String aciklama = oku("Açıklama: ");

            kargoYonetimi.durumVeKonumGuncelle(
                    takipNo,
                    yeniDurum,
                    yeniKonum,
                    aciklama,
                    gorevli);
            System.out.println("Kargo durumu güncellendi.");
        } catch (KargoBulunamadiException | TeslimEdilmisKargoException e) {
            System.out.println("Hata: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private KargoDurumu durumOku() {
        while (true) {
            System.out.println("Yeni durum:");
            KargoDurumu[] durumlar = KargoDurumu.guncellenebilirDurumlar();
            for (int i = 0; i < durumlar.length; i++) {
                System.out.println((i + 1) + ". " + durumlar[i]);
            }
            System.out.print("Seçiminiz: ");

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Durum seçimi için giriş bulunamadı.");
            }

            String secim = scanner.nextLine().trim();
            try {
                int index = Integer.parseInt(secim) - 1;
                if (index >= 0 && index < durumlar.length) {
                    return durumlar[index];
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Geçersiz durum seçimi.");
        }
    }

    private String oku(String soru) {
        System.out.print(soru);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }
}
