package kargo.kargo;

import java.util.List;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public interface KargoYonetilebilir {

    String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            KargoGorevlisi gorevli);

    String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            String icerik,
            KargoGorevlisi gorevli);

    void durumVeKonumGuncelle(
            String takipNo,
            KargoDurumu yeniDurum,
            Konum yeniKonum,
            String aciklama,
            KargoGorevlisi gorevli);

    void teslimKoduOlustur(String takipNo, KargoGorevlisi gorevli);

    List<Kargo> dagitimKargolariGetir(KargoGorevlisi gorevli);

    void teslimEt(String takipNo, String teslimKodu, KargoGorevlisi gorevli);

    void teslimEdilemedi(String takipNo, KargoGorevlisi gorevli);
}
