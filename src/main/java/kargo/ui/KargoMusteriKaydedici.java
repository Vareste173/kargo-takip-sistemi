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
        Gonderici kayitli = musteriYonetimi.gondericiBul(temizTelefon).orElse(null);
        if (kayitli != null) {
            String temizAdSoyad = adSoyad == null ? null : adSoyad.trim();
            if (kayitli.getAdSoyad().equals(temizAdSoyad)) {
                return kayitli;
            }
            throw new IllegalArgumentException(
                    "Bu telefon numarası farklı bir göndericiyle kayıtlı.");
        }
        return musteriYonetimi.gondericiEkle(adSoyad, temizTelefon, adres);
    }

    Alici aliciBulVeyaEkle(String adSoyad, String telefon, String teslimAdresi) {
        String temizTelefon = telefon == null ? null : telefon.trim();
        return musteriYonetimi.aliciBul(temizTelefon)
                .orElseGet(() -> musteriYonetimi.aliciEkle(adSoyad, temizTelefon, teslimAdresi));
    }
}
