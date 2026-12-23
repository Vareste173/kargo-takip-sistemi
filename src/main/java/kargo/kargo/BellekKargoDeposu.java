package kargo.kargo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BellekKargoDeposu implements KargoDeposu {

    private final Map<String, Kargo> kargolar = new HashMap<>();

    @Override
    public void kaydet(Kargo kargo) {
        if (kargo == null) {
            throw new IllegalArgumentException("Kargo boş olamaz.");
        }
        kargolar.put(kargo.getTakipNo(), kargo);
    }

    @Override
    public Kargo bul(String takipNo) {
        return kargolar.get(takipNo);
    }

    @Override
    public List<Kargo> tumunuGetir() {
        return List.copyOf(kargolar.values());
    }
}
