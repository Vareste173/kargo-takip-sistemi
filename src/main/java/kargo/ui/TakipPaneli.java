package kargo.ui;

import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoHareketi;
import kargo.takip.KargoSorgulanabilir;
import kargo.takip.TakipGorunumu;

public class TakipPaneli {
    private static final DateTimeFormatter TARIH_BICIMI =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final Scanner scanner;
    private final KargoSorgulanabilir sorgu;
    private final boolean teslimKoduGoster;

    public TakipPaneli(Scanner scanner, KargoSorgulanabilir sorgu) {
        this(scanner, sorgu, false);
    }

    public TakipPaneli(
            Scanner scanner,
            KargoSorgulanabilir sorgu,
            boolean teslimKoduGoster) {
        if (scanner == null || sorgu == null) {
            throw new IllegalArgumentException("Okuyucu ve sorgu servisi boş olamaz.");
        }
        this.scanner = scanner;
        this.sorgu = sorgu;
        this.teslimKoduGoster = teslimKoduGoster;
    }

    public void calistir() {
        System.out.println("--- Kargo Takip ---");
        System.out.print("Takip numarası (geri dönmek için boş bırakın): ");

        if (!scanner.hasNextLine()) {
            return;
        }
        String takipNo = scanner.nextLine().trim();
        if (takipNo.isEmpty()) {
            return;
        }

        try {
            TakipGorunumu gorunum = sorgu.takipBilgisiGetir(takipNo);
            yazdir(gorunum);
        } catch (KargoBulunamadiException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private void yazdir(TakipGorunumu gorunum) {
        System.out.println();
        System.out.println("Takip No   : " + gorunum.getTakipNo());
        System.out.println("Gönderici  : " + gorunum.getGondericiAdi());
        System.out.println("Alıcı      : " + gorunum.getAliciAdi());
        System.out.println("Güncel durum: " + gorunum.getGuncelDurum());
        if (teslimKoduGoster && gorunum.getTeslimKodu() != null) {
            System.out.println("Teslim kodu: " + gorunum.getTeslimKodu());
        }
        System.out.println("Hareket geçmişi:");

        for (KargoHareketi hareket : gorunum.getHareketGecmisi()) {
            System.out.println(" - " + hareket.getZaman().format(TARIH_BICIMI)
                    + " | " + hareket.getDurum()
                    + " | " + hareket.getKonum().getSehir()
                    + " / " + hareket.getKonum().getSubeAdi()
                    + " | " + hareket.getAciklama());
        }
        System.out.println();
    }
}