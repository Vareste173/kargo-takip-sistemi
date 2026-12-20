# Çalışma Rehberi

Bu dosya, projede nasıl çalışacağımızı ve Jira'daki (KTS) görevlerin ne olduğunu açıklar. Koda başlamadan önce okuyun.

İlgili dosyalar: [`README.md`](../README.md) · [`docs/GOREV_DAGILIMI.md`](GOREV_DAGILIMI.md) · [`docs/uml-sinif-diyagrami.png`](uml-sinif-diyagrami.png)

## 1. Tasarım özeti

Sistem üç modüle ayrılmıştır: **müşteri**, **kargo**, **takip**. Bunlara bir de konsol arayüzü (**ui**) paketi eklenir. Uygulama konsol tabanlıdır (proje formu gereği).

```
ui  ->  takip  ->  kargo  ->  musteri
```

- Bağımlılık tek yönlüdür, döngü yoktur. Örneğin `kargo` paketi `takip` paketini bilmez.
- Servisler birbirine **arayüzler** üzerinden bağlanır (`KargoDeposu`, `TakipNoUretici` vb.).
- Müşteri tarafı yalnızca sorgulayabilir (`KargoSorgulanabilir`). Kargo oluşturma ve güncelleme yalnızca kargo görevlisine açıktır (`KargoYonetilebilir`).

## 2. Klasör yapısı

Java'da `package kargo.musteri;` satırı, dosyanın `kargo/musteri/` klasöründe durmasını gerektirir. Klasör yapısı paketle uyuşmazsa derleyici hata verir.

```
src/main/java/kargo/
  musteri/   -> Kisi, Gonderici, Alici, MusteriYonetilebilir, MusteriServisi,
                MusteriDeposu, BellekMusteriDeposu
  kargo/     -> Kargo, KargoHareketi, KargoDurumu, Konum, KargoGorevlisi,
                KargoYonetilebilir, KargoServisi, KargoDeposu, BellekKargoDeposu,
                TakipNoUretici, KargoBulunamadiException, TeslimEdilmisKargoException
  takip/     -> KargoSorgulanabilir, TakipServisi, TakipGorunumu, HashTakipNoUretici
  ui/        -> Rol, GirisPaneli, AnaMenu, MusteriPaneli, KargoPaneli, TakipPaneli
```

Dosyalar mutlaka `src/main/java/kargo/...` altına konulur. Proje köküne koymayın.

## 3. Çalışma akışı

1. Jira'da size atanmış görevi **Devam Ediyor**'a çekin.
2. `main` dalından kendi dalınızı açın. Dal adına Jira numarasını yazın:
   `feature/<isim>-KTS-<no>-<konu>` (örnek: `feature/medine-KTS-4-kisi`)
3. Commit mesajları kısa ve anlamlı olsun. Başına Jira numarasını ekleyin:
   `KTS-4 Kisi sınıfı eklendi`
4. `main`'e doğrudan push yoktur. Pull Request açın, **en az bir kişi** incelesin.
5. PR birleştirilince Jira'da görevi **Tamamlandı**'ya çekin.
6. Kodu yazan kişi, kodu sunumda açıklayabilmelidir.

## 4. Çalışma sırası

Görevler sırayla yapılır, çünkü birbirine bağlıdır. Bir görev başka birinin sınıfına ihtiyaç duyuyorsa o PR birleşene kadar beklenir.

1. **Sprint 0 – Hazırlık:** Paket klasörleri, Git kuralları, README ve diyagram.
2. **Sprint 1 – Veri sınıfları ve arayüzler:** Herkes kendi veri sınıflarını ve arayüzlerini yazar. Medine'nin `Kisi`, `Gonderici`, `Alici`, `Konum` sınıfları **önce** birleşmelidir. Diğerleri bunlara bağlıdır.
3. **Sprint 2 – Servisler:** Herkes kendi servisini yazar.
4. **Sprint 3 – Arayüz ve birleştirme:** Herkes kendi panelini yazar. Hayrunnisa `AnaMenu`'de tüm nesneleri birbirine bağlar.
5. **Sprint 4 – Test ve teslim:** Test, diyagram kontrolü, uçtan uca deneme ve sunum.

## 5. Görevler (Jira)

Jira numarası, bilet başlığındaki numarayla eşleşir (örnek: `KTS-5` = "1.2 Gonderici ve Alici").

### Medine

| KTS | Görev | Bağımlı |
|-----|-------|---------|
| KTS-1 | 0.1 Paket klasörlerini aç ve repoya yükle | – |
| KTS-2 | 0.2 Git kuralını belirle | – |
| KTS-3 | 0.3 Diyagramı `docs/` altına ekle, README'yi güncelle | – |
| KTS-4 | 1.1 `Kisi` (abstract) | – |
| KTS-5 | 1.2 `Gonderici` ve `Alici` | KTS-4 |
| KTS-6 | 1.3 `Konum` | – |
| KTS-7 | 1.4 `KargoGorevlisi` | KTS-4, KTS-6 |
| KTS-8 | 1.5 `MusteriYonetilebilir` arayüzü | KTS-5 |
| KTS-9 | 1.6 `Rol` enum | – |
| KTS-35 | 2.1a `MusteriDeposu` arayüzü ve `BellekMusteriDeposu` | KTS-5 |
| KTS-19 | 2.1 `MusteriServisi` | KTS-8, KTS-36 |
| KTS-24 | 3.1 `MusteriPaneli` | KTS-19 |
| KTS-29 | 4.1 Müşteri ve kişi sınıfları testleri | KTS-19 |
| KTS-33 | 4.5 Kod ile UML diyagramını karşılaştır | KTS-28 |

### Saliha

| KTS | Görev | Bağımlı |
|-----|-------|---------|
| KTS-10 | 1.7 `KargoDurumu` enum | – |
| KTS-11 | 1.8 `KargoHareketi` | KTS-6, KTS-7, KTS-10 |
| KTS-12 | 1.9 `Kargo` | KTS-5, KTS-10, KTS-11 |
| KTS-13 | 1.10 `KargoDeposu` arayüzü | KTS-12 |
| KTS-14 | 1.11 `KargoYonetilebilir` arayüzü | KTS-5, KTS-6, KTS-7, KTS-10 |
| KTS-20 | 2.2 `BellekKargoDeposu` | KTS-13 |
| KTS-21 | 2.3 `KargoServisi` | KTS-14, KTS-15, KTS-16, KTS-20 |
| KTS-25 | 3.2 `GirisPaneli` | KTS-9 |
| KTS-26 | 3.3 `KargoPaneli` | KTS-21 |
| KTS-30 | 4.2 Kargo oluşturma, güncelleme ve teslim edilmiş kargo testi | KTS-21 |
| KTS-34 | 4.6 Sunum hazırlığı (slaytları toplar) | KTS-32 |

### Hayrunnisa

| KTS | Görev | Bağımlı |
|-----|-------|---------|
| KTS-15 | 1.12 `KargoBulunamadiException` ve `TeslimEdilmisKargoException` | – |
| KTS-16 | 1.13 `TakipNoUretici` arayüzü | KTS-5 |
| KTS-17 | 1.14 `TakipGorunumu` | KTS-10, KTS-11 |
| KTS-18 | 1.15 `KargoSorgulanabilir` arayüzü | KTS-17 |
| KTS-22 | 2.4 `HashTakipNoUretici` | KTS-16 |
| KTS-23 | 2.5 `TakipServisi` | KTS-13, KTS-15, KTS-18, KTS-20 |
| KTS-27 | 3.4 `TakipPaneli` | KTS-23 |
| KTS-28 | 3.5 `AnaMenu` (rol seçimine göre konsol menüsü, `main`, nesneleri bağlama) | KTS-22, KTS-24, KTS-25, KTS-26, KTS-27 |
| KTS-31 | 4.3 Geçersiz ve tekrarlanan takip kodu testi | KTS-22, KTS-23 |
| KTS-32 | 4.4 Uçtan uca deneme (görevli kargo açar, müşteri sorgular) | KTS-28 |

Uçtan uca denemede çıkan hatayı, hatalı sınıfın sahibi düzeltir. Sunumda herkes kendi sınıflarını anlatır.

## 6. Kod kuralları

Bu kurallar SOLID'e uyumu korumak içindir.

- **Bağımlılık enjeksiyonu:** Servisler ihtiyaç duydukları nesneleri **kurucudan** alır. Servisin içinde `new BellekKargoDeposu()` gibi somut sınıf **oluşturulmaz**. Nesneler yalnızca `AnaMenu`'de birbirine bağlanır (örnek: `new MusteriServisi(new BellekMusteriDeposu())`).
- **Arayüze bağımlılık:** Paneller servisin somut sınıfına değil arayüzüne bağlıdır (`MusteriYonetilebilir`, `KargoYonetilebilir`, `KargoSorgulanabilir`).
- **Tek sorumluluk:** Veri sınıflarına iş mantığı koymayın. Örneğin `Kisi` içine "kargo gönder" gibi bir metot eklemeyin.
- **Doğrulama:** Boş ya da `null` değer, kurucuda `IllegalArgumentException` ile reddedilir. `Kisi` içindeki `zorunlu(...)` metodunu alt sınıflarda kullanın.
- **`toString()`:** Veri sınıflarında okunur bir `toString()` bulunur.
- **Değişmezlik:** Alanlar `private final` olsun, gereksiz setter yazmayın.
- **Liste dönüşü:** `Kargo.getHareketler()` listenin kopyasını ya da değiştirilemez halini döndürsün.
- **Hatalar:** Geçersiz takip kodunda `KargoBulunamadiException`, teslim edilmiş kargo güncellenmeye çalışılırsa `TeslimEdilmisKargoException` fırlatılır.
- **İsimler:** Sınıf ve metot adları diyagramdaki gibi yazılır. Değişiklik gerekirse diyagramı da güncelleyin.

## 7. Derleme ve çalıştırma

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out kargo.ui.AnaMenu
```

Gereksinim: JDK 17+ (hazır framework kullanılmaz, yalnızca Java standart kütüphanesi). Çalıştırma komutundaki sınıf adı, `main` metodunu hangi sınıfa koyduğumuza göre güncellenir.
