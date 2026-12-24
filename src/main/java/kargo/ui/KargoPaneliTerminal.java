package kargo.ui;
import java.util.Scanner;
import java.util.List;
import java.util.EnumSet;
import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoDurumu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoOzelligi;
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
    private final GorevliHesapDeposu gorevliHesapDeposu;

    public KargoPaneliTerminal(
            Scanner scanner,
            KargoYonetilebilir kargoYonetimi,
            MusteriYonetilebilir musteriYonetimi,
            KargoGorevlisi gorevli) {
        this(scanner, kargoYonetimi, musteriYonetimi, gorevli, null);
    }

    public KargoPaneliTerminal(
            Scanner scanner,
            KargoYonetilebilir kargoYonetimi,
            MusteriYonetilebilir musteriYonetimi,
            KargoGorevlisi gorevli,
            GorevliHesapDeposu gorevliHesapDeposu) {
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
        this.gorevliHesapDeposu = gorevliHesapDeposu;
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
            String gondericiAdi = oku("Gönderici ad soyad: ");
            String gondericiTelefon = oku("Gönderici telefon: ");
            String gondericiSehir = sehirOku("Gönderici ili:");
            String gondericiIlce = ilceOku(gondericiSehir);
            TurkiyeSubeleri.cikisSubesiniDogrula(
                    gondericiSehir,
                    gondericiIlce,
                    gorevli.getGorevSubesi());

            String aliciAdi = oku("Alıcı ad soyad: ");
            String aliciTelefon = oku("Alıcı telefon: ");
            String aliciSehir = sehirOku("Alıcı ili:");
            String aliciIlce = ilceOku(aliciSehir);
            String gondericiAdres = adresOlustur(gondericiIlce, gondericiSehir);
            String aliciAdres = adresOlustur(aliciIlce, aliciSehir);
            EnumSet<KargoOzelligi> ozellikler = ozellikleriOku();
            if (gondericiAdi.isBlank()
                    || gondericiTelefon.isBlank()
                    || aliciAdi.isBlank()
                    || aliciTelefon.isBlank()) {
                throw new IllegalArgumentException("Gönderici ve alıcı bilgileri boş bırakılamaz.");
            }
            KargoMusteriKaydedici.telefonlarAyniKontrolEt(
                    gondericiTelefon,
                    aliciTelefon);
            Gonderici gonderici = musteriKaydedici.gondericiBulVeyaEkle(
                    gondericiAdi, gondericiTelefon, gondericiAdres);
            Alici alici = musteriKaydedici.aliciBulVeyaEkle(
                    aliciAdi, aliciTelefon, aliciAdres);
            Konum varisSubesi = ilceKonumunaGoreSubeBul(aliciSehir, aliciIlce);

            String takipNo = kargoYonetimi.kargoOlustur(
                    gonderici, alici, ozellikler, varisSubesi, gorevli);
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
            DagitimGorevlisi dagitimGorevlisi = yeniDurum == KargoDurumu.DAGITIMDA
                    ? dagitimGorevlisiSec()
                    : null;
            Konum yeniKonum = yeniDurum == KargoDurumu.SUBEDEN_CIKTI
                            || yeniDurum == KargoDurumu.DAGITIM_SUBESINE_GIDIYOR
                    ? hedefKonumuOku()
                    : gorevli.getGorevSubesi();
            System.out.println("Şube: " + gorevli.getGorevSubesi().getSubeAdi());

            kargoYonetimi.durumVeKonumGuncelle(
                    takipNo,
                    yeniDurum,
                    yeniKonum,
                    yeniDurum.toString(),
                    gorevli,
                    dagitimGorevlisi);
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

    private DagitimGorevlisi dagitimGorevlisiSec() {
        if (gorevliHesapDeposu == null) {
            throw new IllegalStateException("Dağıtım görevlisi kayıt deposu kullanılabilir değil.");
        }
        List<GorevliHesabi> gorevliler = gorevliHesapDeposu.gorevlileriGetir(
                gorevli.getGorevSubesi().getSehir(),
                gorevli.getGorevSubesi().getSubeAdi(),
                GorevliTuru.DAGITIM_GOREVLISI);
        if (gorevliler.isEmpty()) {
            throw new IllegalArgumentException(
                    "Bu şubede kayıtlı dağıtım görevlisi bulunamadı.");
        }
        while (true) {
            System.out.println("Dağıtım görevlisi seçin:");
            for (int i = 0; i < gorevliler.size(); i++) {
                System.out.println((i + 1) + ". " + gorevliler.get(i));
            }
            System.out.print("Seçiminiz: ");
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Dağıtım görevlisi seçimi için giriş bulunamadı.");
            }
            try {
                int secim = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (secim >= 0 && secim < gorevliler.size()) {
                    GorevliHesabi hesap = gorevliler.get(secim);
                    return new DagitimGorevlisi(
                            hesap.getAdSoyad(),
                            "0000000000",
                            hesap.getSicilNo(),
                            new Konum(
                                    hesap.getSehir(),
                                    hesap.getIlce(),
                                    hesap.getSubeAdi()));
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Geçersiz görevli seçimi.");
        }
    }

    private String sehirOku(String baslik) {
        return secenekOku(baslik, TurkiyeSubeleri.sehirleriGetir());
    }

    private String ilceOku(String sehir) {
        return secenekOku("İlçe seçin:", TurkiyeSubeleri.ilceleriGetir(sehir));
    }

    private Konum hedefKonumuOku() {
        String sehir = sehirOku("Hedef ili seçin:");
        String ilce = ilceOku(sehir);
        return ilceKonumunaGoreSubeBul(sehir, ilce);
    }

    private Konum ilceKonumunaGoreSubeBul(String sehir, String ilce) {
        if (!TurkiyeSubeleri.ilceleriGetir(sehir).contains(ilce)) {
            throw new IllegalArgumentException("Girilen il ve ilçe eşleşmiyor.");
        }
        return new Konum(sehir, ilce, TurkiyeSubeleri.subeAdiGetir(sehir, ilce));
    }

    private String secenekOku(String baslik, List<String> secenekler) {
        while (true) {
            System.out.println(baslik);
            for (int i = 0; i < secenekler.size(); i++) {
                System.out.println((i + 1) + ". " + secenekler.get(i));
            }
            System.out.print("Seçiminiz: ");
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Seçim için giriş bulunamadı.");
            }
            try {
                int secim = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (secim >= 0 && secim < secenekler.size()) {
                    return secenekler.get(secim);
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Geçersiz seçim.");
        }
    }

    private EnumSet<KargoOzelligi> ozellikleriOku() {
        KargoOzelligi[] secenekler = KargoOzelligi.values();
        while (true) {
            System.out.println("Kargo özellik numaralarını virgülle girin (0 = özellik yok):");
            for (int i = 0; i < secenekler.length; i++) {
                System.out.println((i + 1) + ". " + secenekler[i]);
            }
            System.out.print("Seçiminiz: ");
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Kargo özellikleri için giriş bulunamadı.");
            }
            String secim = scanner.nextLine().trim();
            EnumSet<KargoOzelligi> sonuc = EnumSet.noneOf(KargoOzelligi.class);
            if (secim.isEmpty() || "0".equals(secim)) {
                return sonuc;
            }
            try {
                for (String parca : secim.split(",")) {
                    int index = Integer.parseInt(parca.trim()) - 1;
                    if (index < 0 || index >= secenekler.length) {
                        throw new NumberFormatException();
                    }
                    sonuc.add(secenekler[index]);
                }
                return sonuc;
            } catch (NumberFormatException ignored) {
                System.out.println("Geçersiz özellik seçimi.");
            }
        }
    }

    private String adresOlustur(String ilce, String sehir) {
        return ilce + ", " + sehir;
    }
}
