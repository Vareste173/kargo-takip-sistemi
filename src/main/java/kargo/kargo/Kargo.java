package kargo.kargo;
/* Kargo sınıfı, kargo bilgilerini ve hareketlerini saklar. */
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class Kargo implements Serializable {
    /* Kargo sınıfı, kargo bilgilerini ve hareketlerini saklar. */
    private static final long serialVersionUID = 1L;

    private final String takipNo;
    private final String icerik;
    private String teslimKodu;
    private boolean teslimKoduGonderildi;
    private final Gonderici gonderici;
    private final Alici alici;
    private final List<KargoHareketi> hareketler;
    private KargoDurumu guncelDurum;

    public Kargo(String takipNo, Gonderici gonderici, Alici alici, KargoHareketi ilkHareket) {
        this(takipNo, gonderici, alici, ilkHareket, "İçerik belirtilmedi", "0000");
    }

    public Kargo(
            String takipNo,
            Gonderici gonderici,
            Alici alici,
            KargoHareketi ilkHareket,
            String teslimKodu) {
        this(takipNo, gonderici, alici, ilkHareket, "İçerik belirtilmedi", teslimKodu);
    }

    public Kargo(
            String takipNo,
            Gonderici gonderici,
            Alici alici,
            KargoHareketi ilkHareket,
            String icerik,
            String teslimKodu) {
        this.takipNo = zorunlu(takipNo, "Takip numarası");
        this.icerik = zorunlu(icerik, "Kargo içeriği");
        if (gonderici == null) {
            throw new IllegalArgumentException("Gönderici boş olamaz.");
        }
        if (alici == null) {
            throw new IllegalArgumentException("Alıcı boş olamaz.");
        }
        if (ilkHareket == null) {
            throw new IllegalArgumentException("İlk hareket boş olamaz.");
        }
        this.gonderici = gonderici;
        this.alici = alici;
        this.teslimKodu = teslimKodu(teslimKodu);
        this.teslimKoduGonderildi = false;
        this.hareketler = new ArrayList<>();
        this.hareketler.add(ilkHareket);
        this.guncelDurum = ilkHareket.getDurum();
    }
    
    public String getTakipNo() {
        return takipNo;
    }

    public String getIcerik() {
        return icerik == null ? "İçerik belirtilmedi" : icerik;
    }

    public String getTeslimKodu() {
        return teslimKodu;
    }

    public boolean teslimKoduGonderildiMi() {
        return teslimKoduGonderildi;
    }

    public void teslimKoduAta(String teslimKodu) {
        this.teslimKodu = teslimKodu(teslimKodu);
        this.teslimKoduGonderildi = true;
    }

    public Gonderici getGonderici() {
        return gonderici;
    }

    public Alici getAlici() {
        return alici;
    }

    public KargoDurumu getGuncelDurum() {
        return guncelDurum;
    }

    public List<KargoHareketi> getHareketler() {
        return List.copyOf(hareketler);
    }

    public void hareketEkle(KargoHareketi hareket) {
        if (hareket == null) {
            throw new IllegalArgumentException("Kargo hareketi boş olamaz.");
        }
        hareketler.add(hareket);
        guncelDurum = hareket.getDurum();
    }

    @Override
    public String toString() {
        return "Kargo{"
                + "takipNo='" + takipNo + '\''
                + ", icerik='" + getIcerik() + '\''
                + ", gonderici='" + gonderici.getAdSoyad() + '\''
                + ", alici='" + alici.getAdSoyad() + '\''
                + ", guncelDurum=" + guncelDurum
                + ", hareketler=" + hareketler
                + '}';
    }

    private static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }

    private static String teslimKodu(String deger) {
        if (deger == null) {
            return null;
        }
        if (!deger.matches("\\d{4}")) {
            throw new IllegalArgumentException("Teslim kodu dört haneli olmalıdır.");
        }
        return deger;
    }
}
