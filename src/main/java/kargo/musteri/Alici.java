package kargo.musteri;

public class Alici extends Kisi {

    private static final long serialVersionUID = 1L;

    private final String teslimAdresi;

    public Alici(String adSoyad, String telefon, String teslimAdresi) {
        super(adSoyad, telefon);
        this.teslimAdresi = zorunlu(teslimAdresi, "Teslim adresi");
    }

    public String getTeslimAdresi() {
        return teslimAdresi;
    }

}
