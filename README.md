# Kargo Takip ve Yönetim Sistemi

Nesneye Yönelik Programlama Laboratuvarı dönem projesi. Java ile geliştirilen, konsol ve Swing arayüzleri bulunan bir kargo takip ve yönetim sistemi.

## Grup Üyeleri

| Üye | Ad Soyad | Sorumluluk |
|-----|----------|------------|
| 1 | Medine Gül Enser | Kişi sınıfları, müşteri servisi, konum, rol |
| 2 | Saliha Esma Sönmezsoy | Kargo çekirdeği, depolama, giriş paneli |
| 3 | Hayrunnisa Sarı | Takip, takip kodu üretimi, hatalar, ana menü |

Ayrıntılı görev listesi: [`docs/GOREV_DAGILIMI.md`](docs/GOREV_DAGILIMI.md)

## Özellikler

- Gönderici ve alıcı bilgilerinin sisteme eklenmesi
- Benzersiz takip numarası ile kargo oluşturma ve gönderiye gönderici, alıcı ve kargo bilgilerinin atanması
- Takip numarası ile kargo bilgisi ve güncel durum sorgulama
- Kargo görevlisi tarafından kargo durumunun ve konumunun güncellenmesi
- Kargo hareketlerinin log olarak tutulması ve görüntülenmesi
- Görevli kayıt/giriş ekranında 81 il ve tüm gerçek ilçelerine göre şube seçimi; eski merkez şube hesapları da desteklenir
- Başlangıç görevli listesi ve sonradan kaydedilen görevli hesaplarının dosyada kalıcı tutulması
- Şube görevlisinin dağıtıma çıkarırken aynı şubedeki dağıtım görevlisini seçmesi
- Dağıtım görevlisine yalnızca kendisine atanmış dağıtım kargolarının gösterilmesi
- Kargo giriş yapan şubede doğrudan “Şubede” durumuyla oluşturulur; gönderici adresi görevlinin şube bölgesiyle eşleşmelidir
- Hareketler: Şubede → Şubeden çıktı → Transfer merkezine giriyor → Transfer merkezinde → Dağıtım şubesine gidiyor → Dağıtım şubesinde → Dağıtımda → Teslim edildi
- Sevk sonrası işlem yetkisi kargonun kalıcı kayıttaki güncel konumuna göre doğrulanır; önceki şube artık işlem yapamaz
- Transfer ve dağıtım şubesine sevklerde hedef il/ilçe girilir; dağıtım şubesi alıcının kayıtlı varış şubesiyle eşleşmelidir
- Dört haneli teslim koduyla teslim doğrulama ve teslim edilemedi akışı
- Kargo oluştururken gönderici ve alıcı il/ilçelerinin seçilmesi; adres alanlarının bu seçimlerden oluşturulması ve çıkış şubesinin ilçe eşleşmesiyle kontrolü
- İçerik ve açıklama alanları yerine taşıma özelliklerinin (kırılabilir/ağır vb.) seçilmesi
- Oluşturulan takip kodunun panoya otomatik kopyalanması ve kopyalamanın doğrulanması
- Transfer ve dağıtım hedeflerinin elle yazmak yerine tüm ilçe şubeleri listesinden seçilmesi
- Durum güncellemede hedef ilin seçilmesinin ardından yalnızca o ile ait şubelerin listelenmesi
- Takip kodu sorgusunda gönderici/alıcı özetinin ve tüm kargo aşamalarının numaralı kartlarla gösterilmesi
- Kargo görevlisi ekranında takip numarası, kişi, telefon ve şubeye göre filtrelenebilir kargo listesi
- Görevli müşteri işlemlerinde telefon numarasıyla gönderilen/alınan kargoların sayılı gruplar, takip kodu özetleri ve seçilebilir detay akışıyla gösterilmesi
- Kargo detayında teslim kodunun gönderici/alıcı bilgilerinden sonra, hareket şemasından önce gösterilmesi
- Durum güncellemelerinde görevlinin bağlı olduğu şubenin korunması

## Kullanıcı Rolleri

Uygulama açılışında rol seçilir.

- **Şube görevlisi:** Telefon numarasıyla müşterinin gönderdiği ve aldığı kargoları arar, takip koduyla kargo taraflarını ve tüm hareketleri sorgular, kargo oluşturur ve kargo durumunu günceller.
- **Dağıtım görevlisi:** Kendisine atanmış dağıtım kargolarını görür, teslim kodunu doğrular veya kargoyu şubeye döndürür.
- **Gönderici / Alıcı (müşteri):** Yalnızca takip numarası ile kargo bilgisini ve hareket geçmişini görür.

## Tasarım

Sistem üç modüle ayrılmıştır: **müşteri**, **kargo** ve **takip**. Bunlara konsol arayüzü (**ui**) paketi eklenir.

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
| Soyutlama | `Kisi` soyut sınıfı ve `MusteriYonetilebilir`, `KargoYonetilebilir`, `KargoListeleyebilir`, `KargoSorgulanabilir` arayüzleri |

### SOLID

- **SRP:** Müşteri, kargo ve takip işleri ayrı servislerde (`MusteriServisi`, `KargoServisi`, `TakipServisi`). Verinin saklanması servislerden ayrı depo sınıflarındadır (`MusteriDeposu`, `KargoDeposu`).
- **OCP:** Yeni bir takip kodu üretim yöntemi, `TakipNoUretici` arayüzü gerçekleştirilerek eklenir, mevcut kod değişmez.
- **LSP:** `Gonderici`, `Alici` ve `KargoGorevlisi`, `Kisi` yerine kullanılabilir.
- **ISP:** Takip (`KargoSorgulanabilir`), kargo listeleme (`KargoListeleyebilir`) ve yönetim (`KargoYonetilebilir`, `MusteriYonetilebilir`) ayrı arayüzlerdir. Müşteri yalnızca takip sorgulayabilir.
- **DIP:** Servisler somut sınıflara değil arayüzlere (`MusteriDeposu`, `KargoDeposu`, `TakipNoUretici`) bağlıdır. Nesneler `AnaMenu` içinde kurucuyla bağlanır.

## Proje Yapısı

```
src/main/java/kargo/
  musteri/   -> Kisi, Gonderici, Alici, MusteriYonetilebilir, MusteriServisi,
                MusteriDeposu, BellekMusteriDeposu
  kargo/     -> Kargo, KargoHareketi, KargoDurumu, Konum, KargoGorevlisi,
                KargoYonetilebilir, KargoListeleyebilir, KargoServisi, KargoDeposu,
                BellekKargoDeposu,
                TakipNoUretici, KargoBulunamadiException, TeslimEdilmisKargoException
  takip/     -> KargoSorgulanabilir, TakipServisi, TakipGorunumu, HashTakipNoUretici
  ui/        -> Rol, GirisPaneli, AnaMenu, MusteriPaneli, KargoPaneli, TakipPaneli
```

Java'da paket adı klasör yapısıyla aynı olmalıdır (`package kargo.musteri;` → `src/main/java/kargo/musteri/`).

## Çalıştırma

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out kargo.ui.AnaMenu
```

Gereksinim: JDK 17+ (hazır framework kullanılmaz, yalnızca Java standart kütüphanesi). Uygulama başlatan `AnaMenu` sınıfı yazıldığında çalışır.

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
