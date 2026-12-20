package kargo.musteri;

import java.util.Optional;

/**
 * Müşteri iş kurallarını uygular (örneğin aynı telefonla ikinci kayıt yapılamaz).
 * Kayıtların nerede saklandığını bilmez, bunun için {@link MusteriDeposu} kullanır.
 */
public class MusteriServisi implements MusteriYonetilebilir {

    private final MusteriDeposu deposu;

    public MusteriServisi(MusteriDeposu deposu) {
        if (deposu == null) {
            throw new IllegalArgumentException("Müşteri deposu boş olamaz.");
        }
        this.deposu = deposu;
    }

    @Override
    public Gonderici gondericiEkle(String adSoyad, String telefon, String adres) {
        Gonderici gonderici = new Gonderici(adSoyad, telefon, adres);
        if (deposu.gondericiBul(gonderici.getTelefon()).isPresent()) {
            throw new IllegalArgumentException("Bu telefon numarasıyla kayıtlı bir gönderici zaten var.");
        }
        deposu.gondericiKaydet(gonderici);
        return gonderici;
    }

    @Override
    public Alici aliciEkle(String adSoyad, String telefon, String teslimAdresi) {
        Alici alici = new Alici(adSoyad, telefon, teslimAdresi);
        if (deposu.aliciBul(alici.getTelefon()).isPresent()) {
            throw new IllegalArgumentException("Bu telefon numarasıyla kayıtlı bir alıcı zaten var.");
        }
        deposu.aliciKaydet(alici);
        return alici;
    }

    @Override
    public Optional<Gonderici> gondericiBul(String telefon) {
        return deposu.gondericiBul(telefon);
    }

    @Override
    public Optional<Alici> aliciBul(String telefon) {
        return deposu.aliciBul(telefon);
    }
}