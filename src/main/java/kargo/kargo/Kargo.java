package kargo.kargo;

import java.util.ArrayList;
import java.util.List;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class Kargo {

    private final String takipNo;
    private final Gonderici gonderici;
    private final Alici alici;
    private final List<KargoHareketi> hareketler;
    private KargoDurumu guncelDurum;

    public Kargo(String takipNo, Gonderici gonderici, Alici alici, KargoHareketi ilkHareket) {
        this.takipNo = zorunlu(takipNo, "Takip numarası");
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
        this.hareketler = new ArrayList<>();
        this.hareketler.add(ilkHareket);
        this.guncelDurum = ilkHareket.getDurum();
    }
    
    public String getTakipNo() {
        return takipNo;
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
}
