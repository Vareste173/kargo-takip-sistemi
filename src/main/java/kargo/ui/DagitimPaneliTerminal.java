package kargo.ui;

import java.util.List;
import java.util.Scanner;

import kargo.kargo.Kargo;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoYonetilebilir;

public class DagitimPaneliTerminal {

    private final Scanner scanner;
    private final KargoYonetilebilir kargoYonetimi;
    private final KargoGorevlisi gorevli;

    public DagitimPaneliTerminal(
            Scanner scanner,
            KargoYonetilebilir kargoYonetimi,
            KargoGorevlisi gorevli) {
        if (scanner == null || kargoYonetimi == null || gorevli == null) {
            throw new IllegalArgumentException("Okuyucu, kargo yönetimi ve görevli boş olamaz.");
        }
        this.scanner = scanner;
        this.kargoYonetimi = kargoYonetimi;
        this.gorevli = gorevli;
    }

    public void calistir() {
        while (true) {
            List<Kargo> kargolar = kargoYonetimi.dagitimKargolariGetir(gorevli);
            System.out.println("--- Dağıtım Kargoları ---");
            if (kargolar.isEmpty()) {
                System.out.println("Bugün dağıtılacak kargo yoktur.");
            }
            for (int i = 0; i < kargolar.size(); i++) {
                Kargo kargo = kargolar.get(i);
                System.out.println((i + 1) + ". " + kargo.getAlici().getAdSoyad()
                        + " | " + kargo.getAlici().getTelefon()
                        + " | " + kargo.getAlici().getTeslimAdresi());
            }
            System.out.println("0. Geri");
            System.out.print("Kargo seçin: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String secim = scanner.nextLine().trim();
            if ("0".equals(secim)) {
                return;
            }
            try {
                int index = Integer.parseInt(secim) - 1;
                if (index < 0 || index >= kargolar.size()) {
                    System.out.println("Geçersiz seçim.");
                    continue;
                }
                adreseGeldi(kargolar.get(index));
            } catch (NumberFormatException e) {
                System.out.println("Geçersiz seçim.");
            }
        }
    }

    private void adreseGeldi(Kargo kargo) {
        try {
            kargoYonetimi.teslimKoduOlustur(kargo.getTakipNo(), gorevli);
            System.out.println("Teslim kodu müşteriye gönderildi.");
            System.out.println("1. Teslim Et");
            System.out.println("2. Teslim Edilemedi");
            System.out.print("Seçiminiz: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String secim = scanner.nextLine().trim();
            if ("1".equals(secim)) {
                System.out.print("Teslim kodu: ");
                String kod = scanner.hasNextLine() ? scanner.nextLine() : "";
                kargoYonetimi.teslimEt(kargo.getTakipNo(), kod, gorevli);
                System.out.println("Kargo müşteriye teslim edildi");
            } else if ("2".equals(secim)) {
                kargoYonetimi.teslimEdilemedi(kargo.getTakipNo(), gorevli);
                System.out.println("Kargo şubeye döndü.");
            } else {
                System.out.println("Geçersiz seçim.");
            }
        } catch (RuntimeException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }
}
