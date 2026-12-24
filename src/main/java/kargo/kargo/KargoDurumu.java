package kargo.kargo;

import java.util.Arrays;

public enum KargoDurumu {
    KAYIT_ALINDI("Kayıt alındı"),
    SUBEDE("Şubede"),
    SUBEDEN_CIKTI("Şubeden çıktı"),
    TRANSFER_MERKEZINE_GIDIYOR("Transfer merkezine giriyor"),
    TRANSFER_MERKEZINDE("Transfer merkezinde"),
    DAGITIM_SUBESINE_GIDIYOR("Dağıtım şubesine gidiyor"),
    DAGITIM_SUBESINDE("Dağıtım şubesinde"),
    DAGITIMDA("Dağıtımda"),
    TESLIM_EDILDI("Teslim edildi");

    private final String gorunenAd;

    KargoDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }

    public static KargoDurumu[] guncellenebilirDurumlar() {
        return Arrays.stream(values())
                .filter(durum -> durum != KAYIT_ALINDI && durum != SUBEDE)
                .toArray(KargoDurumu[]::new);
    }
}
