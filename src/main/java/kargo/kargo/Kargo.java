package kargo.kargo;
/* Kargo sınıfı, kargo bilgilerini ve hareketlerini saklar. */
import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class Kargo implements Serializable {
    /* Kargo sınıfı, kargo bilgilerini ve hareketlerini saklar. */
    private static final long serialVersionUID = 1L;

    private final String takipNo;
    private final String icerik;
    private final String aciklama;
    private final Set<KargoOzelligi> ozellikler;
    private final Konum varisKonumu;
    private String teslimKodu;
    private boolean teslimKoduGonderildi;
    private String dagitimGorevlisiSicilNo;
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
        this(
                takipNo,
                gonderici,
                alici,
                ilkHareket,
                icerik,
                "Açıklama belirtilmedi",
                Set.of(),
                teslimKodu);
    }

    public Kargo(
            String takipNo,
            Gonderici gonderici,
            Alici alici,
            KargoHareketi ilkHareket,
            String icerik,
            String aciklama,
            Set<KargoOzelligi> ozellikler,
            String teslimKodu) {
        this(
                takipNo,
                gonderici,
                alici,
                ilkHareket,
                icerik,
                aciklama,
                ozellikler,
                null,
                teslimKodu);
    }

    public Kargo(
            String takipNo,
            Gonderici gonderici,
            Alici alici,
            KargoHareketi ilkHareket,
            String icerik,
            String aciklama,
            Set<KargoOzelligi> ozellikler,
            Konum varisKonumu,
            String teslimKodu) {
        this.takipNo = zorunlu(takipNo, "Takip numarası");
        this.icerik = istegeBagli(icerik);
        this.aciklama = istegeBagli(aciklama);
        if (ozellikler == null || ozellikler.stream().anyMatch(ozellik -> ozellik == null)) {
            throw new IllegalArgumentException("Kargo özellikleri geçersiz.");
        }
        this.ozellikler = ozellikler.isEmpty()
                ? Set.of()
                : Set.copyOf(EnumSet.copyOf(ozellikler));
        this.varisKonumu = varisKonumu;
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
        return icerik == null ? "" : icerik;
    }

    public String getAciklama() {
        return aciklama == null ? "" : aciklama;
    }

    public Set<KargoOzelligi> getOzellikler() {
        return ozellikler == null ? Set.of() : ozellikler;
    }

    public Konum getVarisKonumu() {
        return varisKonumu;
    }

    public String getTeslimKodu() {
        return teslimKodu;
    }

    public boolean teslimKoduGonderildiMi() {
        return teslimKoduGonderildi;
    }

    public String getDagitimGorevlisiSicilNo() {
        return dagitimGorevlisiSicilNo;
    }

    public void dagitimGorevlisiniAta(String sicilNo) {
        if (sicilNo != null && sicilNo.isBlank()) {
            throw new IllegalArgumentException("Dağıtım görevlisi sicil numarası boş olamaz.");
        }
        dagitimGorevlisiSicilNo = sicilNo == null ? null : sicilNo.trim();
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

    public Konum getGuncelKonum() {
        return hareketler.get(hareketler.size() - 1).getKonum();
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
                + ", ozellikler=" + getOzellikler()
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

    private static String istegeBagli(String deger) {
        return deger == null ? "" : deger.trim();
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
