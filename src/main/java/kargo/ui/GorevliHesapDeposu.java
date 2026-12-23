package kargo.ui;

import java.util.Optional;

public interface GorevliHesapDeposu {

    void kaydet(GorevliHesabi hesap);

    Optional<GorevliHesabi> bul(String adSoyad, String subeAdi);
}
