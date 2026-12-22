# Kargo Takip ve Yönetim Sistemi

Nesneye Yönelik Programlama Laboratuvarı dönem projesi. Java ile geliştirilen, **Swing pencere arayüzlü** (ve konsol sürümü de bulunan) bir kargo takip ve yönetim sistemi.

## Grup Üyeleri

| Üye | Ad Soyad | Sorumluluk |
|-----|----------|------------|
| 1 | Medine Gül Enser | Kişi sınıfları, müşteri servisi, konum, rol |
| 2 | Saliha Esma Sönmezsoy | Kargo çekirdeği, depolama, kargo paneli |
| 3 | Hayrunnisa Sarı | Takip, takip kodu üretimi, hatalar, ana pencere |

Ayrıntılı görev listesi: [`docs/GOREV_DAGILIMI.md`](docs/GOREV_DAGILIMI.md)

## Özellikler

- Gönderici ve alıcı bilgilerinin sisteme eklenmesi
- Benzersiz takip numarası ile kargo oluşturma ve gönderiye gönderici, alıcı ve kargo bilgilerinin atanması
- Takip numarası ile kargo bilgisi ve güncel durum sorgulama
- Kargo görevlisi tarafından kargo durumunun ve konumunun güncellenmesi
- Kargo hareketlerinin log olarak tutulması ve görüntülenmesi

## Kullanıcı Rolleri

Uygulama açılışında rol seçilir.

- **Kargo görevlisi:** Gönderici ve alıcı ekler, kargo oluşturur, kargo durumunu günceller.
- **Gönderici / Alıcı (müşteri):** Yalnızca takip numarası ile kargo bilgisini ve hareket geçmişini görür.

## Tasarım

Sistem üç modüle ayrılmıştır: **müşteri**, **kargo** ve **takip**. Bunlara arayüz (**ui**) paketi eklenir. Arayüz iki biçimde sunulur: **Swing pencere** (ana sürüm) ve **konsol** (yedek sürüm). İkisi de aynı servisleri kullanır.

```
ui  ->  takip  ->  kargo  ->  musteri
```

Bağımlılık tek yönlüdür, döngü yoktur. Sınıflar birbirine mümkün olduğunca arayüzler üzerinden bağlanır.

### UML Sınıf Diyagramı

![UML](docs/uml-sinif-diyagrami.png)

### OOP prensipleri

| Prensip | Projedeki karşılığı |
|---------|---------------------|
| Kapsülleme | Alanlar `private final`, erişim getter'larla, kurucuda boş değer kontrolü |
| Kalıtım | `Kisi` sınıfından `Gonderici`, `Alici` ve `KargoGorevlisi` türer |
| Çok biçimlilik | `MusteriDeposu`, `KargoDeposu`, `TakipNoUretici` gibi arayüzler farklı sınıflarla gerçekleştirilebilir (örn. `BellekMusteriDeposu`, `BellekKargoDeposu`, `HashTakipNoUretici`) |
| Soyutlama | `Kisi` soyut sınıfı, `MusteriYonetilebilir`, `KargoYonetilebilir`, `KargoSorgulanabilir` arayüzleri |

### SOLID

- **SRP:** Müşteri, kargo ve takip işleri ayrı servislerde (`MusteriServisi`, `KargoServisi`, `TakipServisi`). Verinin saklanması servislerden ayrı depo sınıflarındadır (`MusteriDeposu`, `KargoDeposu`).
- **OCP:** Yeni bir takip kodu üretim yöntemi, `TakipNoUretici` arayüzü gerçekleştirilerek eklenir, mevcut kod değişmez.
- **LSP:** `Gonderici`, `Alici` ve `KargoGorevlisi`, `Kisi` yerine kullanılabilir.
- **ISP:** Sorgulama (`KargoSorgulanabilir`) ve yönetim (`KargoYonetilebilir`, `MusteriYonetilebilir`) ayrı arayüzlerdir. Müşteri yalnızca sorgulayabilir.
- **DIP:** Servisler somut sınıflara değil arayüzlere (`MusteriDeposu`, `KargoDeposu`, `TakipNoUretici`) bağlıdır. Somut sınıflar yalnızca `AnaPencere` (Swing) ve `AnaPencereKonsol` (konsol) içinde `new` ile oluşturulup kurucuyla bağlanır.

## Proje Yapısı

```
src/main/java/kargo/
  musteri/   -> Kisi, Gonderici, Alici, MusteriYonetilebilir, MusteriServisi,
                MusteriDeposu, BellekMusteriDeposu
  kargo/     -> Kargo, KargoHareketi, KargoDurumu, Konum, KargoGorevlisi,
                KargoYonetilebilir, KargoServisi, KargoDeposu, BellekKargoDeposu,
                TakipNoUretici, KargoBulunamadiException, TeslimEdilmisKargoException
  takip/     -> KargoSorgulanabilir, TakipServisi, TakipGorunumu, HashTakipNoUretici
  ui/        -> Rol, AnaPencere, MusteriPaneliSwing, KargoPaneli, KargoMusteriKaydedici,
                TakipPaneliSwing                                  (Swing arayüz)
                AnaPencereKonsol, GirisPaneli, MusteriPaneli,
                KargoPaneliTerminal, TakipPaneli                  (konsol arayüz)
src/test/java/kargo/
  kargo/, musteri/, takip/, ui/ -> düz `main` test sınıfları
```

Java'da paket adı klasör yapısıyla aynı olmalıdır (`package kargo.musteri;` → `src/main/java/kargo/musteri/`).

## Çalıştırma

Komutlar proje kök klasöründen çalıştırılır.

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main -name "*.java")
```

**Pencere (Swing) sürümü:**

```bash
java -cp out kargo.ui.AnaPencere
```

**Konsol sürümü:**

```bash
java -cp out kargo.ui.AnaPencereKonsol
```

Windows PowerShell'de `find` çalışmaz, tek dosya verip `-sourcepath` kullanın:

```powershell
javac -encoding UTF-8 -d out -sourcepath src/main/java src/main/java/kargo/ui/AnaPencere.java
java -cp out kargo.ui.AnaPencere
```

Konsol sürümü için son iki komutta `AnaPencere` yerine `AnaPencereKonsol` yazılır.

**Testler** (örnek):

```powershell
javac -encoding UTF-8 -d out -sourcepath src/main/java src/test/java/kargo/musteri/MusteriServisiTest.java
java -cp out kargo.musteri.MusteriServisiTest
```

Gereksinim: JDK 17+ (hazır framework kullanılmaz, yalnızca Java standart kütüphanesi; Swing JDK ile birlikte gelir).

## Takım Çalışma Kuralları

Ayrıntılar için [`docs/CALISMA_REHBERI.md`](docs/CALISMA_REHBERI.md) dosyasına bakın.

- Görevler Jira'da takip edilir (`KTS-<no>`). Göreve başlarken durumunu **Devam Ediyor**, bitince **Tamamlandı** yapın.
- `main` dalına doğrudan push yok. Herkes kendi dalında çalışır: `feature/<isim>-KTS-<no>-<konu>` (örnek: `feature/medine-KTS-4-kisi`).
- Commit mesajları kısa ve anlamlı olmalı, başında Jira numarası bulunmalı (örnek: `KTS-4 Kisi sınıfı eklendi`).
- Her PR en az bir kişi tarafından incelenir.
- Bir görev başka birinin sınıfına bağlıysa o sınıf `main`'e birleşmeden başlanmaz.
- Kodu yazan kişi, kodu sunumda açıklayabilmelidir.

## Dokümanlar

- [`docs/CALISMA_REHBERI.md`](docs/CALISMA_REHBERI.md) – çalışma akışı ve kod kuralları
- [`docs/GOREV_DAGILIMI.md`](docs/GOREV_DAGILIMI.md) – kim hangi sınıfı yazıyor
- [`docs/Nesne_dönemprojesi.pdf`](docs/Nesne_dönemprojesi.pdf) – proje bilgilendirme formu
