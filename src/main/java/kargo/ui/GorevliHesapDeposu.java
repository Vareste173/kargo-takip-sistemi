package kargo.ui;

import java.util.List;
import java.util.Optional;

public interface GorevliHesapDeposu {

    void kaydet(GorevliHesabi hesap);

    Optional<GorevliHesabi> bul(String adSoyad, String subeAdi);

    default Optional<GorevliHesabi> bul(String adSoyad, String sehir, String subeAdi) {
        return bul(adSoyad, subeAdi);
    }

    List<GorevliHesabi> gorevlileriGetir(
            String sehir,
            String subeAdi,
            GorevliTuru tur);
}
