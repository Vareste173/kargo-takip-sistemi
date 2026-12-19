package kargo.kargo;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public interface KargoYonetilebilir {

    String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            KargoGorevlisi gorevli);

    void durumVeKonumGuncelle(
            String takipNo,
            KargoDurumu yeniDurum,
            Konum yeniKonum,
            String aciklama,
            KargoGorevlisi gorevli);
}
