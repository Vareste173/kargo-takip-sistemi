package kargo.takip;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import kargo.kargo.TakipNoUretici;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class HashTakipNoUretici implements TakipNoUretici {
    private final Set<String> uretilenNumaralar = new HashSet<>();

    @Override
    public String takipNoUret(Gonderici gonderici, Alici alici) {
        if (gonderici == null || alici == null) {
            throw new IllegalArgumentException("Gönderici ve alıcı boş olamaz");
        }
        int deneme = 0;
        String takipNo;
        do {
            int hash = Objects.hash(gonderici.getTelefon(), alici.getTelefon(),
                    System.nanoTime(), deneme++);
            takipNo = "TK" + String.format("%010d", Math.abs((long) hash));
        } while (!uretilenNumaralar.add(takipNo));
        return takipNo;
    }
}
