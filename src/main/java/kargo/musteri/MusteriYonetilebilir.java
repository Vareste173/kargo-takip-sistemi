package kargo.musteri;

import java.util.Optional;

/**
 * Gönderici ve alıcı kayıtlarını yönetme sözleşmesi.
 * Yalnızca kargo görevlisi tarafındaki ekranlar bu arayüzü kullanır.
 */
public interface MusteriYonetilebilir {
    /**
     * Yeni bir gönderici ekler.
     *
     * @param adSoyad   Gönderici adı ve soyadı
     * @param telefon   Gönderici telefon numarası
     * @param adres     Gönderici adresi
     * @return Eklenen gönderici nesnesi
     */
    Gonderici gondericiEkle(String adSoyad, String telefon, String adres);

    /**
     * Yeni bir alıcı ekler.
     *
     * @param adSoyad       Alıcı adı ve soyadı
     * @param telefon       Alıcı telefon numarası
     * @param teslimAdresi  Teslim adresi
     * @return Eklenen alıcı nesnesi
     */
    Alici aliciEkle(String adSoyad, String telefon, String teslimAdresi);

    /**
     * Belirtilen telefon numarasına sahip bir gönderici bulur.
     *
     * @param telefon Gönderici telefon numarası
     * @return Bulunan gönderici nesnesi, bulunamazsa Optional.empty()
     */
    Optional<Gonderici> gondericiBul(String telefon);

    /**
     * Belirtilen telefon numarasına sahip bir alıcı bulur.
     *
     * @param telefon Alıcı telefon numarası
     * @return Bulunan alıcı nesnesi, bulunamazsa Optional.empty()
     */
    Optional<Alici> aliciBul(String telefon);
}
