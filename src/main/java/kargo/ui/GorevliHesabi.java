package kargo.ui;

import java.io.Serializable;

public class GorevliHesabi implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String adSoyad;
    private final String subeAdi;
    private final GorevliTuru tur;
    private final String sicilNo;

    public GorevliHesabi(String adSoyad, String subeAdi, GorevliTuru tur, String sicilNo) {
        this.adSoyad = zorunlu(adSoyad, "Ad soyad");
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

    public GorevliTuru getTur() {
        return tur;
    }

    public String getSicilNo() {
        return sicilNo;
    }

    private static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }
}
