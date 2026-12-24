package kargo.ui;

import java.io.Serializable;

public class GorevliHesabi implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String adSoyad;
    private final String sehir;
    private final String ilce;
    private final String subeAdi;
    private final GorevliTuru tur;
    private final String sicilNo;

    public GorevliHesabi(String adSoyad, String subeAdi, GorevliTuru tur, String sicilNo) {
        this(adSoyad, "Belirtilmedi", "Belirtilmedi", subeAdi, tur, sicilNo);
    }

    public GorevliHesabi(
            String adSoyad,
            String sehir,
            String ilce,
            String subeAdi,
            GorevliTuru tur,
            String sicilNo) {
        this.adSoyad = zorunlu(adSoyad, "Ad soyad");
        this.sehir = zorunlu(sehir, "İl");
        this.ilce = zorunlu(ilce, "İlçe");
        this.subeAdi = zorunlu(subeAdi, "Şube adı");
        if (tur == null) {
            throw new IllegalArgumentException("Görevli türü boş olamaz.");
        }
        this.tur = tur;
        this.sicilNo = zorunlu(sicilNo, "Sicil no");
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getSubeAdi() {
        return subeAdi;
    }

    public String getSehir() {
        return sehir;
    }

    public String getIlce() {
        return ilce;
    }

    public GorevliTuru getTur() {
        return tur;
    }

    public String getSicilNo() {
        return sicilNo;
    }

    @Override
    public String toString() {
        return adSoyad + " (" + sicilNo + ")";
    }

    private static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }
}
