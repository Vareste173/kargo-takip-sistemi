# Kargo Takip ve Yönetim Sistemi

Nesneye Yönelik Programlama Laboratuvarı dönem projesi. Java ile geliştirilen, konsol tabanlı bir kargo takip ve yönetim sistemi.

## Grup Üyeleri
| Üye | GitHub | Sorumluluk |
|-----|--------|------------|
| 1.  |    Medine Gül Enser    |            |
| 2.  |   Hayrunnisa Sarı     |            |
| 3.  |     Saliha Esma Sönmezsoy   |            |

## Özellikler
- Gönderici ve alıcı bilgilerinin sisteme eklenmesi
- Benzersiz takip numarası ile kargo oluşturma
- Takip numarası ile kargo bilgisi ve güncel durum sorgulama
- Kargo görevlisi tarafından durum/konum güncelleme
- Kargo hareketlerinin log olarak tutulması ve görüntülenmesi

## Kullanıcı Rolleri
- **Kargo görevlisi:** kargo oluşturur, durumu günceller
- **Gönderici / Alıcı:** yalnızca takip numarası ile bilgi ve hareket geçmişini görür

## UML Sınıf Diyagramı
![UML](docs/uml-sinif-diyagrami.png)

## Proje Yapısı
```
src/main/java/kargo/
  model/    -> Kisi, Gonderici, Alici, KargoGorevlisi, Kargo, KargoHareketi, Konum, KargoDurumu
  servis/   -> KargoSistemi, TakipNoUretici, HashTakipNoUretici, TakipGorunumu
  arayuz/   -> KargoSorgulanabilir, KargoYonetilebilir
  ui/       -> Konsol menüsü ve Main
```
(Paket dağılımı değişebilir; diyagramla birlikte güncelleyin.)

## Çalıştırma
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out kargo.ui.Main
```
Gereksinim: JDK 17+ (hazır framework kullanılmaz, yalnızca Java standart kütüphanesi).

## Takım Çalışma Kuralları
- `main` dalına doğrudan push yok; herkes kendi dalında çalışır (`feature/<isim>-<konu>`) ve Pull Request açar.
- Her PR en az bir kişi tarafından incelenir.
- Commit mesajları kısa ve anlamlı olmalı (örn. `Kargo sınıfına hareketEkle eklendi`).
- Kodu yazan kişi, kodu sunumda açıklayabilmelidir.
