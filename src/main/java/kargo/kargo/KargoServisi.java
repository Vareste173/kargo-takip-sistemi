package kargo.kargo;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class KargoServisi implements KargoYonetilebilir, KargoListeleyebilir {

    private final KargoDeposu kargoDeposu;
    private final TakipNoUretici takipNoUretici;
    private final SecureRandom rastgele = new SecureRandom();

    public KargoServisi(KargoDeposu kargoDeposu, TakipNoUretici takipNoUretici) {
        if (kargoDeposu == null) {
            throw new IllegalArgumentException("Kargo deposu boş olamaz.");
        }
        if (takipNoUretici == null) {
            throw new IllegalArgumentException("Takip numarası üretici boş olamaz.");
        }
        this.kargoDeposu = kargoDeposu;
        this.takipNoUretici = takipNoUretici;
    }

    @Override
    public String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            KargoGorevlisi gorevli) {
        return kargoOlustur(gonderici, alici, "İçerik belirtilmedi", gorevli);
    }

    @Override
    public String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            String icerik,
            KargoGorevlisi gorevli) {
        if (gonderici == null) {
            throw new IllegalArgumentException("Gönderici boş olamaz.");
        }
        if (alici == null) {
            throw new IllegalArgumentException("Alıcı boş olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }

        String takipNo = takipNoUretici.takipNoUret(gonderici, alici);
        KargoHareketi ilkHareket = new KargoHareketi(
                LocalDateTime.now(),
                KargoDurumu.KAYIT_ALINDI,
                gorevli.getGorevSubesi(),
                "Kargo kaydı oluşturuldu.",
                gorevli);
        Kargo kargo = new Kargo(takipNo, gonderici, alici, ilkHareket, icerik, null);
        kargoDeposu.kaydet(kargo);
        return takipNo;
    }

    @Override
    public void durumVeKonumGuncelle(
            String takipNo,
            KargoDurumu yeniDurum,
            Konum yeniKonum,
            String aciklama,
            KargoGorevlisi gorevli) {
        if (takipNo == null || takipNo.isBlank()) {
            throw new IllegalArgumentException("Takip numarası boş olamaz.");
        }
        String temizTakipNo = takipNo.trim();
        if (yeniDurum == null) {
            throw new IllegalArgumentException("Yeni durum boş olamaz.");
        }
        if (yeniKonum == null) {
            throw new IllegalArgumentException("Yeni konum boş olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        if (!gorevli.getGorevSubesi().getSubeAdi().equals(yeniKonum.getSubeAdi())) {
            throw new IllegalArgumentException(
                    "Kargo konumu görevlinin bağlı olduğu şubeyle aynı olmalıdır.");
        }

        Kargo kargo = kargoDeposu.bul(temizTakipNo);
        if (kargo == null) {
            throw new KargoBulunamadiException(temizTakipNo);
        }
        if (kargo.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI) {
            throw new TeslimEdilmisKargoException(temizTakipNo);
        }

        KargoHareketi hareket = new KargoHareketi(
                LocalDateTime.now(),
                yeniDurum,
                yeniKonum,
                aciklama,
                gorevli);
        kargo.hareketEkle(hareket);
        kargoDeposu.kaydet(kargo);
    }

    @Override
    public void teslimKoduOlustur(String takipNo, KargoGorevlisi gorevli) {
        Kargo kargo = bul(takipNo);
        if (!gorevliyeAtanmis(kargo, gorevli)) {
            throw new IllegalArgumentException("Bu kargo size atanmamış.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new IllegalArgumentException("Kargo dağıtımda değil.");
        }
        String teslimKodu = kargo.getTeslimKodu();
        if (teslimKodu == null) {
            teslimKodu = String.format("%04d", rastgele.nextInt(10000));
        }
        kargo.teslimKoduAta(teslimKodu);
        kargoDeposu.kaydet(kargo);
    }

    @Override
    public List<Kargo> dagitimKargolariGetir(KargoGorevlisi gorevli) {
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        return kargoDeposu.tumunuGetir().stream()
                .filter(kargo -> kargo.getGuncelDurum() == KargoDurumu.DAGITIMDA)
                .filter(kargo -> gorevliyeAtanmis(kargo, gorevli))
                .toList();
    }

    @Override
    public List<Kargo> tumKargalariGetir() {
        return kargoDeposu.tumunuGetir().stream()
                .sorted(Comparator.comparing(Kargo::getTakipNo))
                .toList();
    }

    @Override
    public void teslimEt(String takipNo, String teslimKodu, KargoGorevlisi gorevli) {
        Kargo kargo = bul(takipNo);
        String beklenenKod = kargo.getTeslimKodu();
        if (beklenenKod == null) {
            throw new IllegalArgumentException("Teslim kodu henüz oluşturulmadı.");
        }
        if (!beklenenKod.equals(teslimKodu == null ? "" : teslimKodu.trim())) {
            throw new IllegalArgumentException("Teslim kodu hatalı.");
        }
        if (!gorevliyeAtanmis(kargo, gorevli)) {
            throw new IllegalArgumentException("Bu kargo size atanmamış.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new IllegalArgumentException("Kargo dağıtımda değil.");
        }
        KargoHareketi sonHareket = kargo.getHareketler().get(kargo.getHareketler().size() - 1);
        durumVeKonumGuncelle(
                kargo.getTakipNo(),
                KargoDurumu.TESLIM_EDILDI,
                sonHareket.getKonum(),
                "Kargo müşteriye teslim edildi.",
                gorevli);
    }

    @Override
    public void teslimEdilemedi(String takipNo, KargoGorevlisi gorevli) {
        Kargo kargo = bul(takipNo);
        if (!gorevliyeAtanmis(kargo, gorevli)) {
            throw new IllegalArgumentException("Bu kargo size atanmamış.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new IllegalArgumentException("Kargo dağıtımda değil.");
        }
        durumVeKonumGuncelle(
                kargo.getTakipNo(),
                KargoDurumu.SUBEDE,
                gorevli.getGorevSubesi(),
                "Teslim yapılamadı, kargo şubeye döndü.",
                gorevli);
    }

    private Kargo bul(String takipNo) {
        if (takipNo == null || takipNo.isBlank()) {
            throw new IllegalArgumentException("Takip numarası boş olamaz.");
        }
        Kargo kargo = kargoDeposu.bul(takipNo.trim());
        if (kargo == null) {
            throw new KargoBulunamadiException(takipNo.trim());
        }
        return kargo;
    }

    private boolean gorevliyeAtanmis(Kargo kargo, KargoGorevlisi gorevli) {
        if (!(gorevli instanceof DagitimGorevlisi)) {
            return false;
        }
        List<KargoHareketi> hareketler = kargo.getHareketler();
        KargoHareketi sonHareket = hareketler.get(hareketler.size() - 1);
        return sonHareket.getGorevli().getGorevSubesi().getSubeAdi().equals(
                gorevli.getGorevSubesi().getSubeAdi());
    }
}
