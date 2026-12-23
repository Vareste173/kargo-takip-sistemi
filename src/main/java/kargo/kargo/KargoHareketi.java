package kargo.kargo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class KargoHareketi implements Serializable {

    private static final long serialVersionUID = 1L;

    private final LocalDateTime zaman;
    private final KargoDurumu durum;
    private final Konum konum;
    private final String aciklama;
    private final KargoGorevlisi gorevli;

    public KargoHareketi(
            LocalDateTime zaman,
            KargoDurumu durum,
            Konum konum,
            String aciklama,
            KargoGorevlisi gorevli) {
        if (zaman == null) {
            throw new IllegalArgumentException("Zaman boş olamaz.");
        }
        if (durum == null) {
            throw new IllegalArgumentException("Durum boş olamaz.");
        }
        if (konum == null) {
            throw new IllegalArgumentException("Konum boş olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        this.zaman = zaman;
        this.durum = durum;
        this.konum = konum;
        this.aciklama = zorunlu(aciklama, "Açıklama");
        this.gorevli = gorevli;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }

    public KargoDurumu getDurum() {
        return durum;
    }

    public Konum getKonum() {
        return konum;
    }

    public String getAciklama() {
        return aciklama;
    }

    public KargoGorevlisi getGorevli() {
        return gorevli;
    }

    @Override
    public String toString() {
        return "KargoHareketi{"
                + "zaman=" + zaman
                + ", durum=" + durum
                + ", konum=" + konum.getSehir() + "/" + konum.getIlce() + "/" + konum.getSubeAdi()
                + ", aciklama='" + aciklama + '\''
                + ", gorevli='" + gorevli.getAdSoyad() + " (" + gorevli.getSicilNo() + ")'"
                + '}';
    }

    private static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }
}
