package kargo.kargo;

public class KargoGorevlisiTest {

    @FunctionalInterface
    private interface Kurucu {
        KargoGorevlisi olustur(String adSoyad, String telefon, String sicilNo, Konum sube);
    }

    public static void main(String[] args) {
        Konum konum = new Konum("Ankara", "Cankaya", "Merkez");
        dogrula(SubeGorevlisi::new, konum);
        dogrula(DagitimGorevlisi::new, konum);

        KargoGorevlisi sube = new SubeGorevlisi("Ali Veli", "5551112233", "S-1", konum);
        KargoGorevlisi dagitim = new DagitimGorevlisi("Ayse Kaya", "5552223344", "D-1", konum);
        if (sube.gorevTanimi().equals(dagitim.gorevTanimi())) {
            throw new AssertionError("Gorev tanimlari farkli olmali.");
        }

        System.out.println("Kargo gorevlisi testleri basarili.");
    }

    private static void dogrula(Kurucu kurucu, Konum konum) {
        for (String bos : new String[] {null, "", "   "}) {
            reddetmeli(() -> kurucu.olustur(bos, "5551112233", "G-1", konum));
            reddetmeli(() -> kurucu.olustur("Ali Veli", bos, "G-1", konum));
            reddetmeli(() -> kurucu.olustur("Ali Veli", "5551112233", bos, konum));
        }
        reddetmeli(() -> kurucu.olustur("Ali Veli", "5551112233", "G-1", null));
    }

    private static void reddetmeli(Runnable islem) {
        try {
            islem.run();
        } catch (IllegalArgumentException beklenen) {
            return;
        }
        throw new AssertionError("IllegalArgumentException bekleniyordu.");
    }
}
