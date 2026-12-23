package kargo.kargo;

import java.io.Serializable;

import kargo.musteri.Kisi;

/**
 * Tüm görevlilerin ortak üst sınıfı. Ortak alanlar (ad soyad, telefon, sicil no)
 * burada tutulur, türe özel davranışlar alt sınıflarda tanımlanır.
 */
public abstract class KargoGorevlisi extends Kisi implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String sicilNo;

    protected KargoGorevlisi(String adSoyad, String telefon, String sicilNo) {
        super(adSoyad, telefon);
        this.sicilNo = zorunlu(sicilNo, "Sicil no");
    }

    public String getSicilNo() {
        return sicilNo;
    }

    /** Görevlinin bağlı olduğu şube. Yeni kargonun ilk konumu olarak kullanılır. */
    public abstract Konum getGorevSubesi();

    /** Görevli türünü anlatan metin. Ekranlar {@code instanceof} yerine bunu kullanır. */
    public abstract String gorevTanimi();
}
