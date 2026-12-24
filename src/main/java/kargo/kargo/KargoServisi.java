package kargo.kargo;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;

public class KargoServisi implements KargoYonetilebilir, KargoListeleyebilir {

    private static final int TAKIP_NO_DENEME_SINIRI = 100;

    private final KargoDeposu kargoDeposu;
    private final TakipNoUretici takipNoUretici;
    private final SecureRandom rastgele = new SecureRandom();

    public KargoServisi(KargoDeposu kargoDeposu, TakipNoUretici takipNoUretici) {
        if (kargoDeposu == null) {
            throw new IllegalArgumentException("Kargo deposu boş olamaz.");
        }
        if (takipNoUretici == null) {
            throw new IllegalArgumentException("Takip numarası üretici boş olamaz.");
        }
        this.kargoDeposu = kargoDeposu;
        this.takipNoUretici = takipNoUretici;
    }

    @Override
    public String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            KargoGorevlisi gorevli) {
        return kargoOlustur(gonderici, alici, "İçerik belirtilmedi", gorevli);
    }

    @Override
    public String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            String icerik,
            KargoGorevlisi gorevli) {
        return kargoOlustur(
                gonderici,
                alici,
                icerik,
                "Açıklama belirtilmedi",
                Set.of(),
                gorevli);
    }

    @Override
    public String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            String icerik,
            String aciklama,
            Set<KargoOzelligi> ozellikler,
            KargoGorevlisi gorevli) {
        return kargoOlustur(
                gonderici,
                alici,
                icerik,
                aciklama,
                ozellikler,
                null,
                gorevli);
    }

    @Override
    public String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            Set<KargoOzelligi> ozellikler,
            Konum varisKonumu,
            KargoGorevlisi gorevli) {
        return kargoOlustur(
                gonderici,
                alici,
                "",
                "",
                ozellikler,
                varisKonumu,
                gorevli);
    }

    @Override
    public String kargoOlustur(
            Gonderici gonderici,
            Alici alici,
            String icerik,
            String aciklama,
            Set<KargoOzelligi> ozellikler,
            Konum varisKonumu,
            KargoGorevlisi gorevli) {
        if (gonderici == null) {
            throw new IllegalArgumentException("Gönderici boş olamaz.");
        }
        if (alici == null) {
            throw new IllegalArgumentException("Alıcı boş olamaz.");
        }
        if (gonderici.getTelefon().equals(alici.getTelefon())) {
            throw new IllegalArgumentException(
                    "Gönderici ve alıcı telefon numarası aynı olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }

        String takipNo = benzersizTakipNoUret(gonderici, alici);
        KargoHareketi ilkHareket = new KargoHareketi(
                LocalDateTime.now(),
                KargoDurumu.SUBEDE,
                gorevli.getGorevSubesi(),
                "Kargo şubede kaydedildi.",
                gorevli);
        Kargo kargo = new Kargo(
                takipNo,
                gonderici,
                alici,
                ilkHareket,
                icerik,
                aciklama,
                ozellikler,
                varisKonumu,
                null);
        kargoDeposu.kaydet(kargo);
        return takipNo;
    }

    @Override
    public void durumVeKonumGuncelle(
            String takipNo,
            KargoDurumu yeniDurum,
            Konum yeniKonum,
            String aciklama,
            KargoGorevlisi gorevli) {
        durumVeKonumGuncelle(takipNo, yeniDurum, yeniKonum, aciklama, gorevli, null);
    }

    @Override
    public void durumVeKonumGuncelle(
            String takipNo,
            KargoDurumu yeniDurum,
            Konum yeniKonum,
            String aciklama,
            KargoGorevlisi gorevli,
            DagitimGorevlisi dagitimGorevlisi) {
        if (takipNo == null || takipNo.isBlank()) {
            throw new IllegalArgumentException("Takip numarası boş olamaz.");
        }
        String temizTakipNo = takipNo.trim();
        if (yeniDurum == null) {
            throw new IllegalArgumentException("Yeni durum boş olamaz.");
        }
        if (yeniKonum == null) {
            throw new IllegalArgumentException("Yeni konum boş olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        if (dagitimGorevlisi != null
                && !ayniSube(
                        dagitimGorevlisi.getGorevSubesi(),
                        gorevli.getGorevSubesi())) {
            throw new IllegalArgumentException(
                    "Dağıtım görevlisi kargonun işlem şubesine bağlı olmalıdır.");
        }
        Kargo kargo = kargoDeposu.bul(temizTakipNo);
        if (kargo == null) {
            throw new KargoBulunamadiException(temizTakipNo);
        }
        if (kargo.getGuncelDurum() == KargoDurumu.TESLIM_EDILDI) {
            throw new TeslimEdilmisKargoException(temizTakipNo);
        }
        Konum mevcutKonum = kargo.getGuncelKonum();
        if (!ayniSube(mevcutKonum, gorevli.getGorevSubesi())) {
            throw new IllegalArgumentException(
                    "Bu kargo şu anda "
                            + konumAciklamasi(mevcutKonum)
                            + " konumunda. "
                            + konumAciklamasi(gorevli.getGorevSubesi())
                            + " görevlisi bu kargoda işlem yapamaz.");
        }
        durumGuncellemeYetkisiniDogrula(
                kargo, yeniDurum, yeniKonum, gorevli, dagitimGorevlisi);

        KargoHareketi hareket = new KargoHareketi(
                LocalDateTime.now(),
                yeniDurum,
                yeniKonum,
                aciklama,
                gorevli);
        kargo.hareketEkle(hareket);
        if (yeniDurum == KargoDurumu.DAGITIMDA) {
            kargo.dagitimGorevlisiniAta(
                    dagitimGorevlisi == null ? null : dagitimGorevlisi.getSicilNo());
        } else if (yeniDurum == KargoDurumu.SUBEDE) {
            kargo.dagitimGorevlisiniAta(null);
        }
        kargoDeposu.kaydet(kargo);
    }

    @Override
    public void teslimKoduOlustur(String takipNo, KargoGorevlisi gorevli) {
        Kargo kargo = bul(takipNo);
        if (!gorevliyeAtanmis(kargo, gorevli)) {
            throw new IllegalArgumentException("Bu kargo size atanmamış.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new IllegalArgumentException("Kargo dağıtımda değil.");
        }
        String teslimKodu = kargo.getTeslimKodu();
        if (teslimKodu == null) {
            teslimKodu = String.format("%04d", rastgele.nextInt(10000));
        }
        kargo.teslimKoduAta(teslimKodu);
        kargoDeposu.kaydet(kargo);
    }

    @Override
    public List<Kargo> dagitimKargolariGetir(KargoGorevlisi gorevli) {
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        return kargoDeposu.tumunuGetir().stream()
                .filter(kargo -> kargo.getGuncelDurum() == KargoDurumu.DAGITIMDA)
                .filter(kargo -> gorevliyeAtanmis(kargo, gorevli))
                .toList();
    }

    @Override
    public List<Kargo> tumKargalariGetir() {
        return kargoDeposu.tumunuGetir().stream()
                .sorted(Comparator.comparing(Kargo::getTakipNo))
                .toList();
    }

    @Override
    public void teslimEt(String takipNo, String teslimKodu, KargoGorevlisi gorevli) {
        Kargo kargo = bul(takipNo);
        String beklenenKod = kargo.getTeslimKodu();
        if (beklenenKod == null) {
            throw new IllegalArgumentException("Teslim kodu henüz oluşturulmadı.");
        }
        if (!beklenenKod.equals(teslimKodu == null ? "" : teslimKodu.trim())) {
            throw new IllegalArgumentException("Teslim kodu hatalı.");
        }
        if (!gorevliyeAtanmis(kargo, gorevli)) {
            throw new IllegalArgumentException("Bu kargo size atanmamış.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new IllegalArgumentException("Kargo dağıtımda değil.");
        }
        KargoHareketi sonHareket = kargo.getHareketler().get(kargo.getHareketler().size() - 1);
        durumVeKonumGuncelle(
                kargo.getTakipNo(),
                KargoDurumu.TESLIM_EDILDI,
                sonHareket.getKonum(),
                "Kargo müşteriye teslim edildi.",
                gorevli);
    }

    @Override
    public void teslimEdilemedi(String takipNo, KargoGorevlisi gorevli) {
        Kargo kargo = bul(takipNo);
        if (!gorevliyeAtanmis(kargo, gorevli)) {
            throw new IllegalArgumentException("Bu kargo size atanmamış.");
        }
        if (kargo.getGuncelDurum() != KargoDurumu.DAGITIMDA) {
            throw new IllegalArgumentException("Kargo dağıtımda değil.");
        }
        durumVeKonumGuncelle(
                kargo.getTakipNo(),
                KargoDurumu.SUBEDE,
                gorevli.getGorevSubesi(),
                "Teslim yapılamadı, kargo şubeye döndü.",
                gorevli);
    }

    private Kargo bul(String takipNo) {
        if (takipNo == null || takipNo.isBlank()) {
            throw new IllegalArgumentException("Takip numarası boş olamaz.");
        }
        Kargo kargo = kargoDeposu.bul(takipNo.trim());
        if (kargo == null) {
            throw new KargoBulunamadiException(takipNo.trim());
        }
        return kargo;
    }

    private String benzersizTakipNoUret(Gonderici gonderici, Alici alici) {
        for (int deneme = 0; deneme < TAKIP_NO_DENEME_SINIRI; deneme++) {
            String takipNo = takipNoUretici.takipNoUret(gonderici, alici);
            if (kargoDeposu.bul(takipNo) == null) {
                return takipNo;
            }
        }
        throw new IllegalStateException(
                "Benzersiz takip numarası üretilemedi; kargo kaydedilmedi.");
    }

    private boolean gorevliyeAtanmis(Kargo kargo, KargoGorevlisi gorevli) {
        if (!(gorevli instanceof DagitimGorevlisi)) {
            return false;
        }
        List<KargoHareketi> hareketler = kargo.getHareketler();
        KargoHareketi sonHareket = hareketler.get(hareketler.size() - 1);
        if (!ayniSube(sonHareket.getKonum(), gorevli.getGorevSubesi())) {
            return false;
        }
        String atanmisSicilNo = kargo.getDagitimGorevlisiSicilNo();
        return atanmisSicilNo != null && atanmisSicilNo.equals(gorevli.getSicilNo());
    }

    private void durumGuncellemeYetkisiniDogrula(
            Kargo kargo,
            KargoDurumu yeniDurum,
            Konum yeniKonum,
            KargoGorevlisi gorevli,
            DagitimGorevlisi dagitimGorevlisi) {
        List<KargoHareketi> hareketler = kargo.getHareketler();
        KargoHareketi sonHareket = hareketler.get(hareketler.size() - 1);
        KargoDurumu mevcutDurum = kargo.getGuncelDurum();
        boolean ayniSubede = ayniSube(
                sonHareket.getKonum(), gorevli.getGorevSubesi());

        switch (mevcutDurum) {
            case KAYIT_ALINDI -> {
                if (!(gorevli instanceof SubeGorevlisi)
                        || !ayniSubede
                        || yeniDurum != KargoDurumu.SUBEDE
                        || !ayniSube(gorevli.getGorevSubesi(), yeniKonum)) {
                    throw new IllegalArgumentException(
                            "Kayıt alınan kargo önce çıkış şubesinde kabul edilmelidir.");
                }
            }
            case SUBEDE -> {
                boolean yerelDagitim = yeniDurum == KargoDurumu.DAGITIMDA
                        && kargo.getVarisKonumu() != null
                        && ayniSube(kargo.getVarisKonumu(), gorevli.getGorevSubesi())
                        && ayniSube(gorevli.getGorevSubesi(), yeniKonum);
                if (!(gorevli instanceof SubeGorevlisi)
                        || !ayniSubede
                        || (!yerelDagitim
                                && (yeniDurum != KargoDurumu.SUBEDEN_CIKTI
                                        || ayniSube(gorevli.getGorevSubesi(), yeniKonum)))) {
                    throw new IllegalArgumentException(
                            "Kargo başka bir transfer şubesine sevk edilmeli veya aynı şubedeki "
                                    + "alıcıya dağıtıma çıkarılmalıdır.");
                }
            }
            case SUBEDEN_CIKTI -> {
                if (!(gorevli instanceof SubeGorevlisi)
                        || !ayniSubede
                        || yeniDurum != KargoDurumu.TRANSFER_MERKEZINE_GIDIYOR
                        || !ayniSube(gorevli.getGorevSubesi(), yeniKonum)) {
                    throw new IllegalArgumentException(
                            "Transfer merkezine giriş işlemini yalnızca kargonun bulunduğu şube yapabilir.");
                }
            }
            case TRANSFER_MERKEZINE_GIDIYOR -> {
                if (!(gorevli instanceof SubeGorevlisi)
                        || !ayniSubede
                        || yeniDurum != KargoDurumu.TRANSFER_MERKEZINDE
                        || !ayniSube(gorevli.getGorevSubesi(), yeniKonum)) {
                    throw new IllegalArgumentException(
                            "Transfer merkezine varış kaydını yalnızca o merkezdeki görevli yapabilir.");
                }
            }
            case TRANSFER_MERKEZINDE -> {
                Konum beklenenVarisKonumu = kargo.getVarisKonumu();
                if (!(gorevli instanceof SubeGorevlisi)
                        || !ayniSubede
                        || yeniDurum != KargoDurumu.DAGITIM_SUBESINE_GIDIYOR
                        || beklenenVarisKonumu == null
                        || !ayniSube(beklenenVarisKonumu, yeniKonum)) {
                    throw new IllegalArgumentException(
                            "Transfer merkezi kargoyu yalnızca kayıtlı alıcı dağıtım şubesine sevk edebilir.");
                }
            }
            case DAGITIM_SUBESINE_GIDIYOR -> {
                if (!(gorevli instanceof SubeGorevlisi)
                        || !ayniSubede
                        || yeniDurum != KargoDurumu.DAGITIM_SUBESINDE
                        || !ayniSube(gorevli.getGorevSubesi(), yeniKonum)) {
                    throw new IllegalArgumentException(
                            "Dağıtım şubesinde kabul işlemini yalnızca kargonun ulaştığı şube yapabilir.");
                }
            }
            case DAGITIM_SUBESINDE -> {
                if (!(gorevli instanceof SubeGorevlisi)
                        || !ayniSubede
                        || yeniDurum != KargoDurumu.DAGITIMDA
                        || !ayniSube(gorevli.getGorevSubesi(), yeniKonum)) {
                    throw new IllegalArgumentException(
                            "Kargo yalnızca bulunduğu dağıtım şubesinden dağıtıma çıkarılabilir.");
                }
            }
            case DAGITIMDA -> {
                if (!gorevliyeAtanmis(kargo, gorevli)
                        || (yeniDurum != KargoDurumu.TESLIM_EDILDI
                                && yeniDurum != KargoDurumu.SUBEDE)
                        || !ayniSube(gorevli.getGorevSubesi(), yeniKonum)) {
                    throw new IllegalArgumentException(
                            "Dağıtımdaki kargoyu yalnızca atanan dağıtım görevlisi teslim edebilir "
                                    + "veya şubeye geri getirebilir.");
                }
            }
            case TESLIM_EDILDI -> throw new TeslimEdilmisKargoException(kargo.getTakipNo());
        }

        if (yeniDurum == KargoDurumu.DAGITIMDA) {
            if (!(gorevli instanceof SubeGorevlisi)
                    || dagitimGorevlisi == null
                    || dagitimGorevlisi.getSicilNo().isBlank()
                    || !ayniSube(gorevli.getGorevSubesi(), dagitimGorevlisi.getGorevSubesi())) {
                throw new IllegalArgumentException(
                        "Dağıtıma çıkarken aynı şubeden bir dağıtım görevlisi atanmalıdır.");
            }
        } else if (dagitimGorevlisi != null) {
            throw new IllegalArgumentException(
                    "Dağıtım görevlisi yalnızca dağıtıma çıkışta atanabilir.");
        }
    }

    private static boolean ayniSube(Konum birinci, Konum ikinci) {
        return birinci.getSehir().equals(ikinci.getSehir())
                && birinci.getIlce().equals(ikinci.getIlce());
    }

    private static String konumAciklamasi(Konum konum) {
        return konum.getSehir() + " / " + konum.getIlce() + " / " + konum.getSubeAdi();
    }
}
