package kargo.ui;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriYonetilebilir;

final class KargoMusteriKaydedici {

    private final MusteriYonetilebilir musteriYonetimi;

    KargoMusteriKaydedici(MusteriYonetilebilir musteriYonetimi) {
        if (musteriYonetimi == null) {
            throw new IllegalArgumentException("Müşteri yönetimi boş olamaz.");
        }
        this.musteriYonetimi = musteriYonetimi;
    }

    Gonderici gondericiBulVeyaEkle(String adSoyad, String telefon, String adres) {
        String temizTelefon = telefon == null ? null : telefon.trim();
        return musteriYonetimi.gondericiBul(temizTelefon)
                .orElseGet(() -> musteriYonetimi.gondericiEkle(adSoyad, temizTelefon, adres));
    }

    Alici aliciBulVeyaEkle(String adSoyad, String telefon, String teslimAdresi) {
        String temizTelefon = telefon == null ? null : telefon.trim();
        return musteriYonetimi.aliciBul(temizTelefon)
                .orElseGet(() -> musteriYonetimi.aliciEkle(adSoyad, temizTelefon, teslimAdresi));
    }
}
