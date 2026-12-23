package kargo.musteri;

import java.io.Serializable;

/**
 * Sistemdeki tüm kişilerin (gönderici, alıcı, kargo görevlisi) ortak üst sınıfı.
 */
public abstract class Kisi implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String adSoyad;
    private final String telefon;

    protected Kisi(String adSoyad, String telefon) {
        this.adSoyad = zorunlu(adSoyad, "Ad soyad");
        this.telefon = zorunlu(telefon, "Telefon");
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getTelefon() {
        return telefon;
    }

    /**
     * Boş ya da null değeri reddeder, baştaki/sondaki boşlukları temizleyip döndürür.
     * Alt sınıflar kendi alanlarını doğrularken de kullanır.
     */
    protected static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }

}
