package kargo.kargo;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DosyaKargoDeposu implements KargoDeposu {

    private final Path dosya;
    private final Map<String, Kargo> kargolar;

    public DosyaKargoDeposu(Path dosya) {
        if (dosya == null) {
            throw new IllegalArgumentException("Kargo veri dosyası boş olamaz.");
        }
        this.dosya = dosya;
        this.kargolar = oku();
    }

    @Override
    public synchronized void kaydet(Kargo kargo) {
        if (kargo == null) {
            throw new IllegalArgumentException("Kargo boş olamaz.");
        }
        kargolar.put(kargo.getTakipNo(), kargo);
        yaz();
    }

    @Override
    public synchronized Kargo bul(String takipNo) {
        return kargolar.get(takipNo);
    }

    @Override
    public synchronized List<Kargo> tumunuGetir() {
        return List.copyOf(kargolar.values());
    }

    private Map<String, Kargo> oku() {
        if (!Files.exists(dosya)) {
            return new HashMap<>();
        }
        try (ObjectInputStream akis = new ObjectInputStream(new FileInputStream(dosya.toFile()))) {
            Object veri = akis.readObject();
            if (!(veri instanceof Map<?, ?>)) {
                throw new IllegalStateException("Kargo veri dosyası geçersiz.");
            }
            Map<String, Kargo> yuklenen = new HashMap<>();
            for (Map.Entry<?, ?> kayit : ((Map<?, ?>) veri).entrySet()) {
                if (!(kayit.getKey() instanceof String) || !(kayit.getValue() instanceof Kargo)) {
                    throw new IllegalStateException("Kargo veri dosyası bozuk.");
                }
                yuklenen.put((String) kayit.getKey(), (Kargo) kayit.getValue());
            }
            return yuklenen;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Kargo verisi okunamadı: " + dosya, e);
        }
    }

    private void yaz() {
        try {
            Files.createDirectories(dosya.toAbsolutePath().getParent());
            try (ObjectOutputStream akis = new ObjectOutputStream(
                    new FileOutputStream(dosya.toFile()))) {
                akis.writeObject(kargolar);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Kargo verisi kaydedilemedi: " + dosya, e);
        }
    }
}
