package kargo.ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class BellekGorevliHesapDeposu implements GorevliHesapDeposu {

    private final Map<String, GorevliHesabi> hesaplar = new LinkedHashMap<>();

    @Override
    public synchronized void kaydet(GorevliHesabi hesap) {
        if (hesap == null) {
            throw new IllegalArgumentException("Görevli hesabı boş olamaz.");
        }
        String anahtar = anahtar(hesap.getAdSoyad(), hesap.getSehir(), hesap.getSubeAdi());
        if (hesaplar.containsKey(anahtar)) {
            throw new IllegalArgumentException("Bu ad soyad ve şube ile kayıtlı hesap zaten var.");
        }
        hesaplar.put(anahtar, hesap);
    }

    @Override
    public synchronized Optional<GorevliHesabi> bul(String adSoyad, String subeAdi) {
        if (adSoyad == null || subeAdi == null) {
            return Optional.empty();
        }
        return hesaplar.values().stream()
                .filter(hesap -> esit(hesap.getAdSoyad(), adSoyad))
                .filter(hesap -> esit(hesap.getSubeAdi(), subeAdi))
                .findFirst();
    }

    @Override
    public synchronized Optional<GorevliHesabi> bul(
            String adSoyad,
            String sehir,
            String subeAdi) {
        if (adSoyad == null || sehir == null || subeAdi == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(hesaplar.get(anahtar(adSoyad, sehir, subeAdi)));
    }

    @Override
    public synchronized List<GorevliHesabi> gorevlileriGetir(
            String sehir,
            String subeAdi,
            GorevliTuru tur) {
        if (sehir == null || subeAdi == null || tur == null) {
            return List.of();
        }
        List<GorevliHesabi> sonuc = new ArrayList<>();
        for (GorevliHesabi hesap : hesaplar.values()) {
            if (esit(hesap.getSehir(), sehir)
                    && esit(hesap.getSubeAdi(), subeAdi)
                    && hesap.getTur() == tur) {
                sonuc.add(hesap);
            }
        }
        return List.copyOf(sonuc);
    }

    private static String anahtar(String adSoyad, String sehir, String subeAdi) {
        return normalize(adSoyad) + "|" + normalize(sehir) + "|" + normalize(subeAdi);
    }

    private static boolean esit(String sol, String sag) {
        return sol != null && normalize(sol).equals(normalize(sag));
    }

    private static String normalize(String deger) {
        return deger.trim().toLowerCase(Locale.forLanguageTag("tr-TR"));
    }
}
