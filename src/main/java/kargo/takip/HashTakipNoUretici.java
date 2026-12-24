package kargo.takip;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import kargo.kargo.TakipNoUretici;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class HashTakipNoUretici implements TakipNoUretici {
    private final Set<String> uretilenNumaralar = new HashSet<>();
    private final SecureRandom rastgele = new SecureRandom();

    @Override
    public String takipNoUret(Gonderici gonderici, Alici alici) {
        if (gonderici == null || alici == null) {
            throw new IllegalArgumentException("Gönderici ve alıcı boş olamaz");
        }
        String takipNo;
        do {
            long sayi = Math.floorMod(rastgele.nextLong(), 10_000_000_000L);
            takipNo = String.format(Locale.ROOT, "TK%010d", sayi);
        } while (!uretilenNumaralar.add(takipNo));
        return takipNo;
    }
}
