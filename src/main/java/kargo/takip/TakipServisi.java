package kargo.takip;

import kargo.kargo.Kargo;
import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoDeposu;

public class TakipServisi implements KargoSorgulanabilir {
    private final KargoDeposu deposu;

    public TakipServisi(KargoDeposu deposu) {
        if (deposu == null) {
            throw new IllegalArgumentException("Depo boş olamaz");
        }
        this.deposu = deposu;
    }

    @Override
    public TakipGorunumu takipBilgisiGetir(String takipNo) {
        if (takipNo == null || takipNo.isBlank()) {
            throw new KargoBulunamadiException(String.valueOf(takipNo));
        }
        Kargo kargo = deposu.bul(takipNo.trim());
        if (kargo == null) {
            throw new KargoBulunamadiException(takipNo);
        }

        return new TakipGorunumu(
                kargo.getTakipNo(),
                kargo.getGonderici().getAdSoyad(),
                kargo.getAlici().getAdSoyad(),
                kargo.getGuncelDurum(),
                kargo.teslimKoduGonderildiMi() ? kargo.getTeslimKodu() : null,
                kargo.getHareketler());
    }
}