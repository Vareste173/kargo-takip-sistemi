package kargo.musteri;

public class Gonderici extends Kisi {

    private static final long serialVersionUID = 1L;

    private final String adres;

    public Gonderici(String adSoyad, String telefon, String adres) {
        super(adSoyad, telefon);
        this.adres = zorunlu(adres, "Adres");
    }

    public String getAdres() {
        return adres;
    }

}
