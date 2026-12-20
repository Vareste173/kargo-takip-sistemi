package kargo.ui;

import java.util.Optional;
import java.util.Scanner;

import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriYonetilebilir;

/**
 * Kargo görevlisinin gönderici ve alıcı eklediği, aradığı konsol ekranı.
 */
public class MusteriPaneli {

    private final Scanner scanner;
    private final MusteriYonetilebilir yonetim;

    public MusteriPaneli(Scanner scanner, MusteriYonetilebilir yonetim) {
        if (scanner == null || yonetim == null) {
            throw new IllegalArgumentException("Okuyucu ve müşteri servisi boş olamaz.");
        }
        this.scanner = scanner;
        this.yonetim = yonetim;
    }

    public void calistir() {
        while (true) {
            System.out.println("--- Gönderici / Alıcı İşlemleri ---");
            System.out.println("1. Gönderici ekle");
            System.out.println("2. Alıcı ekle");
            System.out.println("3. Gönderici ara");
            System.out.println("4. Alıcı ara");
            System.out.println("0. Geri");
            System.out.print("Seçiminiz: ");

            if (!scanner.hasNextLine()) {
                return;
            }
            String secim = scanner.nextLine().trim();

            switch (secim) {
                case "1" -> gondericiEkle();
                case "2" -> aliciEkle();
                case "3" -> gondericiAra();
                case "4" -> aliciAra();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Geçersiz seçim. Lütfen menüdeki numaralardan birini girin.");
            }
            System.out.println();
        }
    }

    private void gondericiEkle() {
        String adSoyad = oku("Ad soyad: ");
        String telefon = oku("Telefon: ");
        String adres = oku("Adres: ");
        try {
            Gonderici gonderici = yonetim.gondericiEkle(adSoyad, telefon, adres);
            System.out.println("Gönderici eklendi: " + gonderici.getAdSoyad() + " (" + gonderici.getTelefon() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private void aliciEkle() {
        String adSoyad = oku("Ad soyad: ");
        String telefon = oku("Telefon: ");
        String teslimAdresi = oku("Teslim adresi: ");
        try {
            Alici alici = yonetim.aliciEkle(adSoyad, telefon, teslimAdresi);
            System.out.println("Alıcı eklendi: " + alici.getAdSoyad() + " (" + alici.getTelefon() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private void gondericiAra() {
        String telefon = oku("Telefon: ");
        Optional<Gonderici> sonuc = yonetim.gondericiBul(telefon);
        if (sonuc.isPresent()) {
            Gonderici g = sonuc.get();
            System.out.println("Ad soyad : " + g.getAdSoyad());
            System.out.println("Telefon  : " + g.getTelefon());
            System.out.println("Adres    : " + g.getAdres());
        } else {
            System.out.println("Bu telefon numarasıyla kayıtlı gönderici bulunamadı.");
        }
    }

    private void aliciAra() {
        String telefon = oku("Telefon: ");
        Optional<Alici> sonuc = yonetim.aliciBul(telefon);
        if (sonuc.isPresent()) {
            Alici a = sonuc.get();
            System.out.println("Ad soyad      : " + a.getAdSoyad());
            System.out.println("Telefon       : " + a.getTelefon());
            System.out.println("Teslim adresi : " + a.getTeslimAdresi());
        } else {
            System.out.println("Bu telefon numarasıyla kayıtlı alıcı bulunamadı.");
        }
    }

    private String oku(String soru) {
        System.out.print(soru);
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }
}