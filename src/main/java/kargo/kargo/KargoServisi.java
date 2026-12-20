package kargo.kargo;
import java.time.LocalDateTime;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class KargoServisi implements KargoYonetilebilir {

    private final KargoDeposu kargoDeposu;
    private final TakipNoUretici takipNoUretici;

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
        Kargo kargo = new Kargo(takipNo, gonderici, alici, ilkHareket);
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
}
