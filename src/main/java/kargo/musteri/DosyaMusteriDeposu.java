package kargo.musteri;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class DosyaMusteriDeposu implements MusteriDeposu {

    private final Path dosya;
    private final Map<String, Gonderici> gondericiler;
    private final Map<String, Alici> aliciler;

    public DosyaMusteriDeposu(Path dosya) {
        if (dosya == null) {
            throw new IllegalArgumentException("Müşteri veri dosyası boş olamaz.");
        }
        this.dosya = dosya;
        Veri veri = oku();
        this.gondericiler = veri.gondericiler;
        this.aliciler = veri.aliciler;
    }

    @Override
    public synchronized void gondericiKaydet(Gonderici gonderici) {
        if (gonderici == null) {
            throw new IllegalArgumentException("Gönderici boş olamaz.");
        }
        gondericiler.put(gonderici.getTelefon(), gonderici);
        yaz();
    }

    @Override
    public synchronized void aliciKaydet(Alici alici) {
        if (alici == null) {
            throw new IllegalArgumentException("Alıcı boş olamaz.");
        }
        aliciler.put(alici.getTelefon(), alici);
        yaz();
    }

    @Override
    public synchronized Optional<Gonderici> gondericiBul(String telefon) {
        return telefon == null
                ? Optional.empty()
                : Optional.ofNullable(gondericiler.get(telefon.trim()));
    }

    @Override
    public synchronized Optional<Alici> aliciBul(String telefon) {
        return telefon == null
                ? Optional.empty()
                : Optional.ofNullable(aliciler.get(telefon.trim()));
    }

    private Veri oku() {
        if (!Files.exists(dosya)) {
            return new Veri(new HashMap<>(), new HashMap<>());
        }
        try (ObjectInputStream akis = new ObjectInputStream(new FileInputStream(dosya.toFile()))) {
            Object veri = akis.readObject();
            if (!(veri instanceof Veri)) {
                throw new IllegalStateException("Müşteri veri dosyası geçersiz.");
            }
            return (Veri) veri;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Müşteri verisi okunamadı: " + dosya, e);
        }
    }

    private void yaz() {
        try {
            Files.createDirectories(dosya.toAbsolutePath().getParent());
            try (ObjectOutputStream akis = new ObjectOutputStream(
                    new FileOutputStream(dosya.toFile()))) {
                akis.writeObject(new Veri(gondericiler, aliciler));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Müşteri verisi kaydedilemedi: " + dosya, e);
        }
    }

    private static final class Veri implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private final Map<String, Gonderici> gondericiler;
        private final Map<String, Alici> aliciler;

        private Veri(Map<String, Gonderici> gondericiler, Map<String, Alici> aliciler) {
            this.gondericiler = gondericiler;
            this.aliciler = aliciler;
        }
    }
}
