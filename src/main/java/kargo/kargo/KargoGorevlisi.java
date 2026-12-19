package kargo.kargo;

import kargo.musteri.Kisi;

public class KargoGorevlisi extends Kisi {

    private final String sicilNo;
    private final Konum gorevSubesi;

    public KargoGorevlisi(String adSoyad, String telefon, String sicilNo, Konum gorevSubesi) {
        super(adSoyad, telefon);
        this.sicilNo = zorunlu(sicilNo, "Sicil no");
        if (gorevSubesi == null) {
            throw new IllegalArgumentException("Görev şubesi boş olamaz.");
        }
        this.gorevSubesi = gorevSubesi;
    }

    public String getSicilNo() {
        return sicilNo;
    }

    public Konum getGorevSubesi() {
        return gorevSubesi;
    }
}
