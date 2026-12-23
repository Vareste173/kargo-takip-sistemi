package kargo.kargo;

import java.util.Arrays;

public enum KargoDurumu {
    KAYIT_ALINDI,
    SUBEDE,
    TRANSFER_MERKEZINDE,
    DAGITIMDA,
    TESLIM_EDILDI;

    public static KargoDurumu[] guncellenebilirDurumlar() {
        return Arrays.stream(values())
                .filter(durum -> durum != KAYIT_ALINDI)
                .toArray(KargoDurumu[]::new);
    }
}
