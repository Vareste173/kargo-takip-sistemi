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
        if (kayitli == null) {
            return musteriYonetimi.gondericiEkle(adSoyad, temizTelefon, adres);
        }
        if (ayniGondericiBilgisi(kayitli, adSoyad, temizTelefon, adres)) {
            return kayitli;
        }
        return new Gonderici(adSoyad, temizTelefon, adres);
    }

    Alici aliciBulVeyaEkle(String adSoyad, String telefon, String teslimAdresi) {
        String temizTelefon = telefon == null ? null : telefon.trim();
        Alici kayitli = musteriYonetimi.aliciBul(temizTelefon).orElse(null);
        if (kayitli == null) {
            return musteriYonetimi.aliciEkle(adSoyad, temizTelefon, teslimAdresi);
        }
        if (ayniAliciBilgisi(kayitli, adSoyad, temizTelefon, teslimAdresi)) {
            return kayitli;
        }
        return new Alici(adSoyad, temizTelefon, teslimAdresi);
    }

    private static boolean ayniGondericiBilgisi(
            Gonderici kayitli,
            String adSoyad,
            String telefon,
            String adres) {
        return kayitli.getAdSoyad().equals(temizle(adSoyad))
                && kayitli.getTelefon().equals(telefon)
                && kayitli.getAdres().equals(temizle(adres));
    }

    private static boolean ayniAliciBilgisi(
            Alici kayitli,
            String adSoyad,
            String telefon,
            String teslimAdresi) {
        return kayitli.getAdSoyad().equals(temizle(adSoyad))
                && kayitli.getTelefon().equals(telefon)
                && kayitli.getTeslimAdresi().equals(temizle(teslimAdresi));
    }

    private static String temizle(String deger) {
        return deger == null ? null : deger.trim();
    }
}
