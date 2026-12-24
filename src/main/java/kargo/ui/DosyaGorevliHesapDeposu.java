package kargo.ui;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.List;

public class DosyaGorevliHesapDeposu implements GorevliHesapDeposu {

    private final Path dosya;
    private final Map<String, GorevliHesabi> hesaplar;

    public DosyaGorevliHesapDeposu(Path dosya) {
        if (dosya == null) {
            throw new IllegalArgumentException("Görevli hesap dosyası boş olamaz.");
        }
        this.dosya = dosya;
        this.hesaplar = new HashMap<>();
        boolean degisti = false;
        for (GorevliHesabi kayit : oku().values()) {
            GorevliHesabi guncel = TurkiyeSubeleri.eskiMerkezHesabiniDuzelt(kayit);
            hesaplar.put(anahtar(guncel.getAdSoyad(), guncel.getSubeAdi()), guncel);
            degisti |= guncel != kayit;
        }
        if (degisti) {
            yaz();
        }
    }

    @Override
    public synchronized void kaydet(GorevliHesabi hesap) {
        if (hesap == null) {
            throw new IllegalArgumentException("Görevli hesabı boş olamaz.");
        }
        hesaplar.put(anahtar(hesap.getAdSoyad(), hesap.getSubeAdi()), hesap);
        yaz();
    }

    @Override
    public synchronized Optional<GorevliHesabi> bul(String adSoyad, String subeAdi) {
        if (adSoyad == null || subeAdi == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(hesaplar.get(anahtar(adSoyad, subeAdi)));
    }

    @Override
    public synchronized List<GorevliHesabi> gorevlileriGetir(
            String sehir,
            String subeAdi,
            GorevliTuru tur) {
        if (sehir == null || subeAdi == null || tur == null) {
            return List.of();
        }
        return hesaplar.values().stream()
                .filter(hesap -> sehir.equals(hesap.getSehir()))
                .filter(hesap -> subeAdi.equals(hesap.getSubeAdi()))
                .filter(hesap -> hesap.getTur() == tur)
                .toList();
    }

    private Map<String, GorevliHesabi> oku() {
        if (!Files.exists(dosya)) {
            return new HashMap<>();
        }
        try (ObjectInputStream akis = new ObjectInputStream(new FileInputStream(dosya.toFile()))) {
            Object veri = akis.readObject();
            if (!(veri instanceof Map<?, ?>)) {
                throw new IllegalStateException("Görevli hesap dosyası geçersiz.");
            }
            Map<String, GorevliHesabi> yuklenen = new HashMap<>();
            for (Map.Entry<?, ?> kayit : ((Map<?, ?>) veri).entrySet()) {
                if (!(kayit.getKey() instanceof String)
                        || !(kayit.getValue() instanceof GorevliHesabi)) {
                    throw new IllegalStateException("Görevli hesap dosyası bozuk.");
                }
                yuklenen.put((String) kayit.getKey(), (GorevliHesabi) kayit.getValue());
            }
            return yuklenen;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Görevli hesapları okunamadı: " + dosya, e);
        }
    }

    private void yaz() {
        try {
            Files.createDirectories(dosya.toAbsolutePath().getParent());
            try (ObjectOutputStream akis = new ObjectOutputStream(
                    new FileOutputStream(dosya.toFile()))) {
                akis.writeObject(hesaplar);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Görevli hesapları kaydedilemedi: " + dosya, e);
        }
    }

    private static String anahtar(String adSoyad, String subeAdi) {
        return (adSoyad.trim() + "|" + subeAdi.trim()).toLowerCase(Locale.forLanguageTag("tr-TR"));
    }
}
