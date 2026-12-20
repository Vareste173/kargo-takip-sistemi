package kargo.musteri;

import java.util.Optional;

/**
 * Gönderici ve alıcı kayıtlarının saklanma sözleşmesi.
 * Servis katmanı verinin nerede tutulduğunu bilmez, yalnızca bu arayüzü kullanır.
 */
public interface MusteriDeposu {

    void gondericiKaydet(Gonderici gonderici);

    void aliciKaydet(Alici alici);

    Optional<Gonderici> gondericiBul(String telefon);

    Optional<Alici> aliciBul(String telefon);
}