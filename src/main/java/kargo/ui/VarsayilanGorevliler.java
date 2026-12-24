package kargo.ui;

import java.nio.file.Path;
import java.util.List;

public final class VarsayilanGorevliler {

    private VarsayilanGorevliler() {
    }

    public static GorevliHesapDeposu kaliciDepoyuHazirla(Path dosya) {
        GorevliHesapDeposu depo = new DosyaGorevliHesapDeposu(dosya);
        for (GorevliHesabi hesap : varsayilanHesaplar()) {
            depo.kaydet(hesap);
        }
        return depo;
    }

    private static List<GorevliHesabi> varsayilanHesaplar() {
        return List.of(
                hesap(
                        "Hayrunnisa Sarı",
                        "Afyonkarahisar",
                        GorevliTuru.SUBE_GOREVLISI,
                        "SEED-AFYON-SUBE"),
                hesap(
                        "Nur Çelik",
                        "Afyonkarahisar",
                        GorevliTuru.DAGITIM_GOREVLISI,
                        "SEED-AFYON-DAGITIM-1"),
                hesap(
                        "Saliha Sönmez",
                        "Afyonkarahisar",
                        GorevliTuru.DAGITIM_GOREVLISI,
                        "SEED-AFYON-DAGITIM-2"),
                hesap(
                        "Medine Enser",
                        "Malatya",
                        GorevliTuru.SUBE_GOREVLISI,
                        "SEED-MALATYA-SUBE"),
                hesap(
                        "İrem Çelik",
                        "Malatya",
                        GorevliTuru.DAGITIM_GOREVLISI,
                        "SEED-MALATYA-DAGITIM"),
                hesap(
                        "Salih K",
                        "Konya",
                        GorevliTuru.SUBE_GOREVLISI,
                        "SEED-KONYA-SUBE"),
                hesap(
                        "Selim",
                        "Konya",
                        GorevliTuru.DAGITIM_GOREVLISI,
                        "SEED-KONYA-DAGITIM"));
    }

    private static GorevliHesabi hesap(
            String adSoyad,
            String sehir,
            GorevliTuru tur,
            String sicilNo) {
        String sube = TurkiyeSubeleri.merkezSubesiniGetir(sehir);
        return new GorevliHesabi(
                adSoyad,
                sehir,
                TurkiyeSubeleri.ilceyiGetir(sehir, sube),
                sube,
                tur,
                sicilNo);
    }
}
