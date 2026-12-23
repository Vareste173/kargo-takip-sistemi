package kargo.takip;

import java.util.List;

import kargo.kargo.KargoDurumu;
import kargo.kargo.KargoHareketi;

public class TakipGorunumu {
    private final String takipNo;
    private final String gondericiAdi;
    private final String aliciAdi;
    private final KargoDurumu guncelDurum;
    private final String teslimKodu;
    private final List<KargoHareketi> hareketGecmisi;

    public TakipGorunumu(String takipNo, String gondericiAdi, String aliciAdi,
                         KargoDurumu guncelDurum, List<KargoHareketi> hareketGecmisi) {
        this(takipNo, gondericiAdi, aliciAdi, guncelDurum, null, hareketGecmisi);
    }

    public TakipGorunumu(String takipNo, String gondericiAdi, String aliciAdi,
                         KargoDurumu guncelDurum, String teslimKodu,
                         List<KargoHareketi> hareketGecmisi) {
        if (takipNo == null || takipNo.isBlank()
                || gondericiAdi == null || gondericiAdi.isBlank()
                || aliciAdi == null || aliciAdi.isBlank()
                || guncelDurum == null || hareketGecmisi == null) {
            throw new IllegalArgumentException("TakipGorunumu alanları boş olamaz");
        }
        this.takipNo = takipNo;
        this.gondericiAdi = gondericiAdi;
        this.aliciAdi = aliciAdi;
        this.guncelDurum = guncelDurum;
        this.teslimKodu = teslimKodu;
        this.hareketGecmisi = List.copyOf(hareketGecmisi);
    }

    public String getTakipNo() { return takipNo; }
    public String getGondericiAdi() { return gondericiAdi; }
    public String getAliciAdi() { return aliciAdi; }
    public KargoDurumu getGuncelDurum() { return guncelDurum; }
    public String getTeslimKodu() { return teslimKodu; }
    public List<KargoHareketi> getHareketGecmisi() { return hareketGecmisi; }
}