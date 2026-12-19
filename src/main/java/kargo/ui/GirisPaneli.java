package kargo.ui;

import java.util.Scanner;

public class GirisPaneli {

    private final Scanner scanner;

    public GirisPaneli(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Giriş okuyucusu boş olamaz.");
        }
        this.scanner = scanner;
    }

    public Rol rolSec() {
        while (true) {
            System.out.println("Rol seçin:");
            System.out.println("1. Müşteri");
            System.out.println("2. Görevli");
            System.out.print("Seçiminiz: ");

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Rol seçimi için giriş bulunamadı.");
            }

            String secim = scanner.nextLine().trim();
            if ("1".equals(secim)) {
                return Rol.MUSTERI;
            }
            if ("2".equals(secim)) {
                return Rol.GOREVLI;
            }

            System.out.println("Geçersiz seçim. Lütfen 1 veya 2 girin.");
        }
    }
}
