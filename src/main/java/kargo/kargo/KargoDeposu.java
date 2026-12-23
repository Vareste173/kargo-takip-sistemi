package kargo.kargo;

import java.util.List;

public interface KargoDeposu {

    void kaydet(Kargo kargo);

    Kargo bul(String takipNo);

    List<Kargo> tumunuGetir();
}

