package kargo.ui;

import java.util.List;
import java.util.function.Predicate;

import kargo.kargo.Kargo;
import kargo.kargo.KargoListeleyebilir;

final class KargoGecmisiGosterici {

    private final KargoListeleyebilir kargoListeleyici;

    KargoGecmisiGosterici(KargoListeleyebilir kargoListeleyici) {
        if (kargoListeleyici == null) {
            throw new IllegalArgumentException("Kargo listeleme servisi boş olamaz.");
        }
        this.kargoListeleyici = kargoListeleyici;
    }

    List<Kargo> aliciKargolari(String telefon) {
        String temizTelefon = telefonTemizle(telefon);
        return kargolariBul(
                kargo -> temizTelefon.equals(kargo.getAlici().getTelefon()));
    }

    List<Kargo> gondericiKargolari(String telefon) {
        String temizTelefon = telefonTemizle(telefon);
        return kargolariBul(
                kargo -> temizTelefon.equals(kargo.getGonderici().getTelefon()));
    }

    private List<Kargo> kargolariBul(Predicate<Kargo> kisiyeAit) {
        return kargoListeleyici.tumKargalariGetir().stream()
                .filter(kisiyeAit)
                .toList();
    }

    private String telefonTemizle(String telefon) {
        if (telefon == null || telefon.isBlank()) {
            throw new IllegalArgumentException("Telefon boş olamaz.");
        }
        return telefon.trim();
    }
}
