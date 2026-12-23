package kargo.kargo;

/** Bir şubeye bağlı olarak dağıtım yapan görevli. */
public class DagitimGorevlisi extends KargoGorevlisi {

    private static final long serialVersionUID = 1L;

    private final Konum bagliSube;

    public DagitimGorevlisi(String adSoyad, String telefon, String sicilNo, Konum bagliSube) {
        super(adSoyad, telefon, sicilNo);
        if (bagliSube == null) {
            throw new IllegalArgumentException("Bağlı olduğu şube boş olamaz.");
        }
        this.bagliSube = bagliSube;
    }

    @Override
    public Konum getGorevSubesi() {
        return bagliSube;
    }

    @Override
    public String gorevTanimi() {
        return "Dağıtım görevlisi";
    }
}
