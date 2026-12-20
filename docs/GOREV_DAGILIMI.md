# Görev Dağılımı

Sistem üç modüle ayrılmıştır: **müşteri**, **kargo** ve **takip**. Üye 1 11, Üye 2 ve Üye 3 9'ar sınıf yazar. Herkes kendi modülüne ait konsol ekranını (panel) da yapar. Bir üyenin sınıfı başka bir paketin içinde olabilir, paket yapısı üç modül olarak kalır.

UML diyagramı: `docs/uml-sinif-diyagrami.png` (Mermaid ile çizilmiştir).

## Özet

| Üye | Ana sorumluluk | Sınıf sayısı |
|-----|----------------|--------------|
| Üye 1 | Kişi sınıfları, müşteri servisi ve deposu, konum, rol | 11 |
| Üye 2 | Kargo çekirdeği, depolama, giriş paneli | 9 |
| Üye 3 | Takip, takip kodu üretimi, hatalar, ana menü | 9 |

## Modül bağımlılıkları

```
ui  ->  takip  ->  kargo  ->  musteri
```

Bağımlılık tek yönlüdür, döngü yoktur. `takip`, `kargo` paketindeki arayüzleri kullanır; `kargo` ise `takip` paketini bilmez. `TakipNoUretici` arayüzü bu yüzden `kargo` paketindedir, gerçekleştirimi (`HashTakipNoUretici`) `takip` paketindedir.

## Üye 1 – Kişi sınıfları ve müşteri servisi

| Sınıf | Paket | Görev |
|-------|-------|-------|
| `Kisi` (abstract) | musteri | Ad soyad, telefon ve kurucu |
| `Gonderici` | musteri | Gönderici adresi |
| `Alici` | musteri | Teslim adresi |
| `MusteriYonetilebilir` (arayüz) | musteri | `gondericiEkle`, `aliciEkle`, `gondericiBul`, `aliciBul` |
| `MusteriDeposu` (arayüz) | musteri | `gondericiKaydet`, `aliciKaydet`, `gondericiBul`, `aliciBul` |
| `BellekMusteriDeposu` | musteri | `Map` ile depolama (telefon numarası anahtar) |
| `MusteriServisi` | musteri | İş kuralları (aynı telefonla ikinci kayıt yapılamaz), `MusteriYonetilebilir` gerçekleştirimi |
| `KargoGorevlisi` | kargo | Sicil no ve görev şubesi (`Kisi`'den türer) |
| `Konum` | kargo | Şehir, ilçe, şube adı |
| `Rol` (enum) | ui | MUSTERI, GOREVLI |
| `MusteriPaneli` | ui | Gönderici/alıcı ekleme ekranı (yalnızca görevli görür) |

## Üye 2 – Kargo çekirdeği

| Sınıf | Paket | Görev |
|-------|-------|-------|
| `Kargo` | kargo | Takip numarası, gönderici, alıcı, güncel durum, hareket listesi |
| `KargoHareketi` | kargo | Zaman, durum, konum, açıklama, işlemi yapan görevli |
| `KargoDurumu` (enum) | kargo | KAYIT_ALINDI, SUBEDE, TRANSFER_MERKEZINDE, DAGITIMDA, TESLIM_EDILDI |
| `KargoYonetilebilir` (arayüz) | kargo | `kargoOlustur`, `durumVeKonumGuncelle` |
| `KargoServisi` | kargo | `KargoYonetilebilir` gerçekleştirimi |
| `KargoDeposu` (arayüz) | kargo | `kaydet`, `bul` |
| `BellekKargoDeposu` | kargo | `Map` ile depolama |
| `GirisPaneli` | ui | Başlangıçta konsoldan rol seçimi (müşteri / görevli) |
| `KargoPaneli` | ui | Kargo oluşturma ve durum güncelleme ekranı (yalnızca görevli görür) |

## Üye 3 – Takip, hatalar ve ana menü

| Sınıf | Paket | Görev |
|-------|-------|-------|
| `TakipNoUretici` (arayüz) | kargo | Takip kodu üretme sözleşmesi |
| `HashTakipNoUretici` | takip | Benzersiz takip kodu üretimi (daha önce üretilenleri tekrar vermez) |
| `KargoSorgulanabilir` (arayüz) | takip | `takipBilgisiGetir` |
| `TakipServisi` | takip | Takip koduyla kargoyu bulur, `TakipGorunumu` döndürür |
| `TakipGorunumu` | takip | Müşteriye gösterilen salt okunur özet ve hareket geçmişi |
| `KargoBulunamadiException` | kargo | Geçersiz takip kodunda fırlatılır |
| `TeslimEdilmisKargoException` | kargo | Teslim edilmiş kargoyu güncellemeye çalışınca fırlatılır |
| `TakipPaneli` | ui | Takip kodu ile sorgulama ekranı (müşteri yalnızca bunu görür) |
| `AnaMenu` | ui | Konsol ana menüsü: seçilen role göre menüyü gösterir, `main` metodu ve nesnelerin kurucuyla bağlanması |

İki istisna sınıfı çok küçüktür (yalnızca bir kurucu), bu yüzden Üye 3'ün yükü dengededir.

## Kullanıcı rolleri

- **Müşteri:** Açılışta rol seçer, yalnızca `TakipPaneli`'ni görür (`KargoSorgulanabilir`).
- **Görevli:** `MusteriPaneli` ve `KargoPaneli`'ni görür (`MusteriYonetilebilir`, `KargoYonetilebilir`).

## Çalışma sırası önerisi

1. **Önce arayüzler ve veri sınıfları:** Üye 1 `Kisi`, `Konum` ve alt sınıflarını, Üye 2 `Kargo`, `KargoHareketi`, `KargoDurumu` sınıflarını yazar. Diğerleri bunlara bağlı olduğu için ilk bunlar bitmeli.
2. **Sonra servisler:** Herkes kendi servisini ve arayüzünü yazar. Üye 3, `KargoDeposu` ve `Kargo` hazır olunca `TakipServisi`'ni yazar.
3. **En son arayüz ve birleştirme:** Herkes kendi panelini yazar. Üye 3 `AnaMenu`'de tüm nesneleri kurucuyla birbirine bağlar.

## Ortak işler

- UML diyagramının güncel tutulması (kod değişince diyagram da değişir)
- Test senaryoları: kargo oluşturma, durum güncelleme, geçersiz takip kodu (`KargoBulunamadiException`), teslim edilmiş kargoyu güncelleme (`TeslimEdilmisKargoException`), tekrarlanan takip kodu
- Sunum hazırlığı: herkes kendi sınıflarını anlatır

## Tasarım gerekçesi (SOLID)

- **SRP:** Eski `KargoSistemi` sınıfı depolama, kargo yönetimi ve sorgulamayı birlikte yapıyordu. Artık `KargoServisi`, `TakipServisi` ve `MusteriServisi` ayrı ayrı tek bir iş yapar. Saklama ise ayrı depo sınıflarındadır (`MusteriDeposu`, `KargoDeposu`).
- **OCP:** Yeni bir takip kodu üretim yöntemi, `TakipNoUretici` arayüzünü gerçekleştiren yeni bir sınıf eklenerek yapılır. Mevcut kod değişmez.
- **LSP:** `Gonderici`, `Alici` ve `KargoGorevlisi`, `Kisi` yerine kullanılabilir. Alt sınıflar davranış ezmez, yalnızca alan ekler.
- **ISP:** Müşteri (`MusteriYonetilebilir`), kargo yönetimi (`KargoYonetilebilir`) ve sorgulama (`KargoSorgulanabilir`) ayrı arayüzlerdir. Müşteri tarafı yalnızca sorgulamayı görür, yönetim metotlarına erişemez.
- **DIP:** Servisler somut `Map` yerine `MusteriDeposu`, `KargoDeposu` ve `TakipNoUretici` arayüzlerine bağlıdır. Üç arayüz paneli de servislerin somut sınıfına değil arayüzüne bağlıdır. Nesneler `AnaMenu` içinde kurucuyla birbirine bağlanır, servislerin içinde `new` ile somut sınıf oluşturulmaz.
