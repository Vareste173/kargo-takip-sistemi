package kargo.kargo;

/** Bir şubede çalışan görevli. */
public class SubeGorevlisi extends KargoGorevlisi {

    private final Konum sube;

    public SubeGorevlisi(String adSoyad, String telefon, String sicilNo, Konum sube) {
        super(adSoyad, telefon, sicilNo);
        if (sube == null) {
            throw new IllegalArgumentException("Çalıştığı şube boş olamaz.");
        }
        this.sube = sube;
    }

    @Override
    public Konum getGorevSubesi() {
        return sube;
    }

    @Override
    public String gorevTanimi() {
        return "Şube görevlisi";
    }
}
