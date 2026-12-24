package kargo.kargo;

import java.io.Serializable;

public class Konum implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String sehir;
    private final String ilce;
    private final String subeAdi;

    public Konum(String sehir, String ilce, String subeAdi) {
        this.sehir = zorunlu(sehir, "Şehir");
        this.ilce = zorunlu(ilce, "İlçe");
        this.subeAdi = zorunlu(subeAdi, "Şube adı");
    }

    public String getSehir() {
        return sehir;
    }

    public String getIlce() {
        return ilce;
    }

    public String getSubeAdi() {
        return subeAdi;
    }

    @Override
    public String toString() {
        return sehir + " / " + ilce + " / " + subeAdi;
    }

    private static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }

}
