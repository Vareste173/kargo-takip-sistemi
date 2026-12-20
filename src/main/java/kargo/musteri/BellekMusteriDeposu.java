package kargo.musteri;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Kayıtları bellekte, telefon numarasına göre tutan depo.
 */
public class BellekMusteriDeposu implements MusteriDeposu {

    private final Map<String, Gonderici> gondericiler = new HashMap<>();
    private final Map<String, Alici> aliciler = new HashMap<>();

    @Override
    public void gondericiKaydet(Gonderici gonderici) {
        if (gonderici == null) {
            throw new IllegalArgumentException("Gönderici boş olamaz.");
        }
        gondericiler.put(gonderici.getTelefon(), gonderici);
    }

    @Override
    public void aliciKaydet(Alici alici) {
        if (alici == null) {
            throw new IllegalArgumentException("Alıcı boş olamaz.");
        }
        aliciler.put(alici.getTelefon(), alici);
    }

    @Override
    public Optional<Gonderici> gondericiBul(String telefon) {
        if (telefon == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(gondericiler.get(telefon.trim()));
    }

    @Override
    public Optional<Alici> aliciBul(String telefon) {
        if (telefon == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(aliciler.get(telefon.trim()));
    }
}