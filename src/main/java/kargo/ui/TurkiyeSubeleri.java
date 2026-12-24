package kargo.ui;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kargo.kargo.Konum;

public final class TurkiyeSubeleri {

    private static final String ILCE_VERILERI = """
Adana|Aladağ,Ceyhan,Çukurova,Feke,İmamoğlu,Karaisalı,Karataş,Kozan,Pozantı,Saimbeyli,Sarıçam,Seyhan,Tufanbeyli,Yumurtalık,Yüreğir
Adıyaman|Besni,Çelikhan,Gerger,Gölbaşı,Kahta,Merkez,Samsat,Sincik,Tut
Afyonkarahisar|Başmakçı,Bayat,Bolvadin,Çay,Çobanlar,Dazkırı,Dinar,Emirdağ,Evciler,Hocalar,İhsaniye,İscehisar,Kızılören,Merkez,Sandıklı,Sinanpaşa,Sultandağı,Şuhut
Ağrı|Diyadin,Doğubayazıt,Eleşkirt,Hamur,Merkez,Patnos,Taşlıçay,Tutak
Amasya|Göynücek,Gümüşhacıköy,Hamamözü,Merkez,Merzifon,Suluova,Taşova
Ankara|Akyurt,Altındağ,Ayaş,Bala,Beypazarı,Çamlıdere,Çankaya,Çubuk,Elmadağ,Etimesgut,Evren,Gölbaşı,Güdül,Haymana,Kahramankazan,Kalecik,Keçiören,Kızılcahamam,Mamak,Nallıhan,Polatlı,Pursaklar,Sincan,Şereflikoçhisar,Yenimahalle
Antalya|Akseki,Aksu,Alanya,Demre,Döşemealtı,Elmalı,Finike,Gazipaşa,Gündoğmuş,İbradı,Kaş,Kemer,Kepez,Konyaaltı,Korkuteli,Kumluca,Manavgat,Muratpaşa,Serik
Artvin|Ardanuç,Arhavi,Borçka,Hopa,Kemalpaşa,Merkez,Murgul,Şavşat,Yusufeli
Aydın|Bozdoğan,Buharkent,Çine,Didim,Efeler,Germencik,İncirliova,Karacasu,Karpuzlu,Koçarlı,Köşk,Kuşadası,Kuyucak,Nazilli,Söke,Sultanhisar,Yenipazar
Balıkesir|Altıeylül,Ayvalık,Balya,Bandırma,Bigadiç,Burhaniye,Dursunbey,Edremit,Erdek,Gömeç,Gönen,Havran,İvrindi,Karesi,Kepsut,Manyas,Marmara,Savaştepe,Sındırgı,Susurluk
Bilecik|Bozüyük,Gölpazarı,İnhisar,Merkez,Osmaneli,Pazaryeri,Söğüt,Yenipazar
Bingöl|Adaklı,Genç,Karlıova,Kiğı,Merkez,Solhan,Yayladere,Yedisu
Bitlis|Adilcevaz,Ahlat,Güroymak,Hizan,Merkez,Mutki,Tatvan
Bolu|Dörtdivan,Gerede,Göynük,Kıbrıscık,Mengen,Merkez,Mudurnu,Seben,Yeniçağa
Burdur|Ağlasun,Altınyayla,Bucak,Çavdır,Çeltikçi,Gölhisar,Karamanlı,Kemer,Merkez,Tefenni,Yeşilova
Bursa|Büyükorhan,Gemlik,Gürsu,Harmancık,İnegöl,İznik,Karacabey,Keles,Kestel,Mudanya,Mustafakemalpaşa,Nilüfer,Orhaneli,Orhangazi,Osmangazi,Yenişehir,Yıldırım
Çanakkale|Ayvacık,Bayramiç,Biga,Bozcaada,Çan,Eceabat,Ezine,Gelibolu,Gökçeada,Lapseki,Merkez,Yenice
Çankırı|Atkaracalar,Bayramören,Çerkeş,Eldivan,Ilgaz,Kızılırmak,Korgun,Kurşunlu,Merkez,Orta,Şabanözü,Yapraklı
Çorum|Alaca,Bayat,Boğazkale,Dodurga,İskilip,Kargı,Laçin,Mecitözü,Merkez,Oğuzlar,Ortaköy,Osmancık,Sungurlu,Uğurludağ
Denizli|Acıpayam,Babadağ,Baklan,Bekilli,Beyağaç,Bozkurt,Buldan,Çal,Çameli,Çardak,Çivril,Güney,Honaz,Kale,Merkezefendi,Pamukkale,Sarayköy,Serinhisar,Tavas
Diyarbakır|Bağlar,Bismil,Çermik,Çınar,Çüngüş,Dicle,Eğil,Ergani,Hani,Hazro,Kayapınar,Kocaköy,Kulp,Lice,Silvan,Sur,Yenişehir
Edirne|Enez,Havsa,İpsala,Keşan,Lalapaşa,Meriç,Merkez,Süloğlu,Uzunköprü
Elazığ|Ağın,Alacakaya,Arıcak,Baskil,Karakoçan,Keban,Kovancılar,Maden,Merkez,Palu,Sivrice
Erzincan|Çayırlı,İliç,Kemah,Kemaliye,Merkez,Otlukbeli,Refahiye,Tercan,Üzümlü
Erzurum|Aşkale,Aziziye,Çat,Hınıs,Horasan,İspir,Karaçoban,Karayazı,Köprüköy,Narman,Oltu,Olur,Palandöken,Pasinler,Pazaryolu,Şenkaya,Tekman,Tortum,Uzundere,Yakutiye
Eskişehir|Alpu,Beylikova,Çifteler,Günyüzü,Han,İnönü,Mahmudiye,Mihalgazi,Mihalıççık,Odunpazarı,Sarıcakaya,Seyitgazi,Sivrihisar,Tepebaşı
Gaziantep|Araban,İslahiye,Karkamış,Nizip,Nurdağı,Oğuzeli,Şahinbey,Şehitkamil,Yavuzeli
Giresun|Alucra,Bulancak,Çamoluk,Çanakçı,Dereli,Doğankent,Espiye,Eynesil,Görele,Güce,Keşap,Merkez,Piraziz,Şebinkarahisar,Tirebolu,Yağlıdere
Gümüşhane|Kelkit,Köse,Kürtün,Merkez,Şiran,Torul
Hakkari|Çukurca,Derecik,Merkez,Şemdinli,Yüksekova
Hatay|Altınözü,Antakya,Arsuz,Belen,Defne,Dörtyol,Erzin,Hassa,İskenderun,Kırıkhan,Kumlu,Payas,Reyhanlı,Samandağ,Yayladağı
Isparta|Aksu,Atabey,Eğirdir,Gelendost,Gönen,Keçiborlu,Merkez,Senirkent,Sütçüler,Şarkikaraağaç,Uluborlu,Yalvaç,Yenişarbademli
Mersin|Akdeniz,Anamur,Aydıncık,Bozyazı,Çamlıyayla,Erdemli,Gülnar,Mezitli,Mut,Silifke,Tarsus,Toroslar,Yenişehir
İstanbul|Adalar,Arnavutköy,Ataşehir,Avcılar,Bağcılar,Bahçelievler,Bakırköy,Başakşehir,Bayrampaşa,Beşiktaş,Beykoz,Beylikdüzü,Beyoğlu,Büyükçekmece,Çatalca,Çekmeköy,Esenler,Esenyurt,Eyüpsultan,Fatih,Gaziosmanpaşa,Güngören,Kadıköy,Kağıthane,Kartal,Küçükçekmece,Maltepe,Pendik,Sancaktepe,Sarıyer,Silivri,Sultanbeyli,Sultangazi,Şile,Şişli,Tuzla,Ümraniye,Üsküdar,Zeytinburnu
İzmir|Aliağa,Balçova,Bayındır,Bayraklı,Bergama,Beydağ,Bornova,Buca,Çeşme,Çiğli,Dikili,Foça,Gaziemir,Güzelbahçe,Karabağlar,Karaburun,Karşıyaka,Kemalpaşa,Kınık,Kiraz,Konak,Menderes,Menemen,Narlıdere,Ödemiş,Seferihisar,Selçuk,Tire,Torbalı,Urla
Kars|Akyaka,Arpaçay,Digor,Kağızman,Merkez,Sarıkamış,Selim,Susuz
Kastamonu|Abana,Ağlı,Araç,Azdavay,Bozkurt,Cide,Çatalzeytin,Daday,Devrekani,Doğanyurt,Hanönü,İhsangazi,İnebolu,Küre,Merkez,Pınarbaşı,Seydiler,Şenpazar,Taşköprü,Tosya
Kayseri|Akkışla,Bünyan,Develi,Felahiye,Hacılar,İncesu,Kocasinan,Melikgazi,Özvatan,Pınarbaşı,Sarıoğlan,Sarız,Talas,Tomarza,Yahyalı,Yeşilhisar
Kırklareli|Babaeski,Demirköy,Kofçaz,Lüleburgaz,Merkez,Pehlivanköy,Pınarhisar,Vize
Kırşehir|Akçakent,Akpınar,Boztepe,Çiçekdağı,Kaman,Merkez,Mucur
Kocaeli|Başiskele,Çayırova,Darıca,Derince,Dilovası,Gebze,Gölcük,İzmit,Kandıra,Karamürsel,Kartepe,Körfez
Konya|Ahırlı,Akören,Akşehir,Altınekin,Beyşehir,Bozkır,Cihanbeyli,Çeltik,Çumra,Derbent,Derebucak,Doğanhisar,Emirgazi,Ereğli,Güneysınır,Hadim,Halkapınar,Hüyük,Ilgın,Kadınhanı,Karapınar,Karatay,Kulu,Meram,Sarayönü,Selçuklu,Seydişehir,Taşkent,Tuzlukçu,Yalıhüyük,Yunak
Kütahya|Altıntaş,Aslanapa,Çavdarhisar,Domaniç,Dumlupınar,Emet,Gediz,Hisarcık,Merkez,Pazarlar,Simav,Şaphane,Tavşanlı
Malatya|Akçadağ,Arapgir,Arguvan,Battalgazi,Darende,Doğanşehir,Doğanyol,Hekimhan,Kale,Kuluncak,Pütürge,Yazıhan,Yeşilyurt
Manisa|Ahmetli,Akhisar,Alaşehir,Demirci,Gölmarmara,Gördes,Kırkağaç,Köprübaşı,Kula,Salihli,Sarıgöl,Saruhanlı,Selendi,Soma,Şehzadeler,Turgutlu,Yunusemre
Kahramanmaraş|Afşin,Andırın,Çağlayancerit,Dulkadiroğlu,Ekinözü,Elbistan,Göksun,Nurhak,Onikişubat,Pazarcık,Türkoğlu
Mardin|Artuklu,Dargeçit,Derik,Kızıltepe,Mazıdağı,Midyat,Nusaybin,Ömerli,Savur,Yeşilli
Muğla|Bodrum,Dalaman,Datça,Fethiye,Kavaklıdere,Köyceğiz,Marmaris,Menteşe,Milas,Ortaca,Seydikemer,Ula,Yatağan
Muş|Bulanık,Hasköy,Korkut,Malazgirt,Merkez,Varto
Nevşehir|Acıgöl,Avanos,Derinkuyu,Gülşehir,Hacıbektaş,Kozaklı,Merkez,Ürgüp
Niğde|Altunhisar,Bor,Çamardı,Çiftlik,Merkez,Ulukışla
Ordu|Akkuş,Altınordu,Aybastı,Çamaş,Çatalpınar,Çaybaşı,Fatsa,Gölköy,Gülyalı,Gürgentepe,İkizce,Kabadüz,Kabataş,Korgan,Kumru,Mesudiye,Perşembe,Ulubey,Ünye
Rize|Ardeşen,Çamlıhemşin,Çayeli,Derepazarı,Fındıklı,Güneysu,Hemşin,İkizdere,İyidere,Kalkandere,Merkez,Pazar
Sakarya|Adapazarı,Akyazı,Arifiye,Erenler,Ferizli,Geyve,Hendek,Karapürçek,Karasu,Kaynarca,Kocaali,Pamukova,Sapanca,Serdivan,Söğütlü,Taraklı
Samsun|19 Mayıs,Alaçam,Asarcık,Atakum,Ayvacık,Bafra,Canik,Çarşamba,Havza,İlkadım,Kavak,Ladik,Salıpazarı,Tekkeköy,Terme,Vezirköprü,Yakakent
Siirt|Baykan,Eruh,Kurtalan,Merkez,Pervari,Şirvan,Tillo
Sinop|Ayancık,Boyabat,Dikmen,Durağan,Erfelek,Gerze,Merkez,Saraydüzü,Türkeli
Sivas|Akıncılar,Altınyayla,Divriği,Doğanşar,Gemerek,Gölova,Gürün,Hafik,İmranlı,Kangal,Koyulhisar,Merkez,Suşehri,Şarkışla,Ulaş,Yıldızeli,Zara
Tekirdağ|Çerkezköy,Çorlu,Ergene,Hayrabolu,Kapaklı,Malkara,Marmaraereğlisi,Muratlı,Saray,Süleymanpaşa,Şarköy
Tokat|Almus,Artova,Başçiftlik,Erbaa,Merkez,Niksar,Pazar,Reşadiye,Sulusaray,Turhal,Yeşilyurt,Zile
Trabzon|Akçaabat,Araklı,Arsin,Beşikdüzü,Çarşıbaşı,Çaykara,Dernekpazarı,Düzköy,Hayrat,Köprübaşı,Maçka,Of,Ortahisar,Sürmene,Şalpazarı,Tonya,Vakfıkebir,Yomra
Tunceli|Çemişgezek,Hozat,Mazgirt,Merkez,Nazımiye,Ovacık,Pertek,Pülümür
Şanlıurfa|Akçakale,Birecik,Bozova,Ceylanpınar,Eyyübiye,Halfeti,Haliliye,Harran,Hilvan,Karaköprü,Siverek,Suruç,Viranşehir
Uşak|Banaz,Eşme,Karahallı,Merkez,Sivaslı,Ulubey
Van|Bahçesaray,Başkale,Çaldıran,Çatak,Edremit,Erciş,Gevaş,Gürpınar,İpekyolu,Muradiye,Özalp,Saray,Tuşba
Yozgat|Akdağmadeni,Aydıncık,Boğazlıyan,Çandır,Çayıralan,Çekerek,Kadışehri,Merkez,Saraykent,Sarıkaya,Sorgun,Şefaatli,Yenifakılı,Yerköy
Zonguldak|Alaplı,Çaycuma,Devrek,Ereğli,Gökçebey,Kilimli,Kozlu,Merkez
Aksaray|Ağaçören,Eskil,Gülağaç,Güzelyurt,Merkez,Ortaköy,Sarıyahşi,Sultanhanı
Bayburt|Aydıntepe,Demirözü,Merkez
Karaman|Ayrancı,Başyayla,Ermenek,Kazımkarabekir,Merkez,Sarıveliler
Kırıkkale|Bahşılı,Balışeyh,Çelebi,Delice,Karakeçili,Keskin,Merkez,Sulakyurt,Yahşihan
Batman|Beşiri,Gercüş,Hasankeyf,Kozluk,Merkez,Sason
Şırnak|Beytüşşebap,Cizre,Güçlükonak,İdil,Merkez,Silopi,Uludere
Bartın|Amasra,Kurucaşile,Merkez,Ulus
Ardahan|Çıldır,Damal,Göle,Hanak,Merkez,Posof
Iğdır|Aralık,Karakoyunlu,Merkez,Tuzluca
Yalova|Altınova,Armutlu,Çınarcık,Çiftlikköy,Merkez,Termal
Karabük|Eflani,Eskipazar,Merkez,Ovacık,Safranbolu,Yenice
Kilis|Elbeyli,Merkez,Musabeyli,Polateli
Osmaniye|Bahçe,Düziçi,Hasanbeyli,Kadirli,Merkez,Sumbas,Toprakkale
Düzce|Akçakoca,Cumayeri,Çilimli,Gölyaka,Gümüşova,Kaynaşlı,Merkez,Yığılca
""";
    private static final Map<String, List<String>> ILCELER = ilceleriYukle();

    private TurkiyeSubeleri() {
    }

    public static List<String> sehirleriGetir() {
        return List.copyOf(ILCELER.keySet());
    }

    public static List<String> ilceleriGetir(String sehir) {
        return ILCELER.getOrDefault(sehir, List.of());
    }

    public static List<String> subeleriGetir(String sehir) {
        if (!ILCELER.containsKey(sehir)) {
            return List.of();
        }
        return ilceleriGetir(sehir).stream()
                .map(ilce -> sehir + " " + ilce + " Şube")
                .toList();
    }

    public static String ilceyiGetir(String sehir, String subeAdi) {
        for (String sube : subeleriGetir(sehir)) {
            if (sube.equals(subeAdi)) {
                if (sube.equals(sehir + " Merkez Şube")) {
                    return merkezIlcesiGetir(sehir);
                }
                return sube.substring(sehir.length() + 1, sube.length() - " Şube".length());
            }
        }
        throw new IllegalArgumentException("Seçilen şube bu ilde bulunamadı.");
    }

    public static String varisSubesiniBul(String sehir, String ilce) {
        if (!ilceleriGetir(sehir).contains(ilce)) {
            throw new IllegalArgumentException("Seçilen ilçe bu ilde bulunamadı.");
        }
        return subeAdiGetir(sehir, ilce);
    }

    public static List<Konum> tumSubeKonumlariGetir() {
        return ILCELER.entrySet().stream()
                .flatMap(il -> il.getValue().stream()
                        .map(ilce -> new Konum(
                                il.getKey(),
                                ilce,
                                il.getKey() + " " + ilce + " Şube")))
                .toList();
    }

    public static String subeAdiGetir(String sehir, String ilce) {
        if (!ilceleriGetir(sehir).contains(ilce)) {
            throw new IllegalArgumentException("Seçilen ilçe bu ilde bulunamadı.");
        }
        return sehir + " " + ilce + " Şube";
    }

    public static String merkezSubesiniGetir(String sehir) {
        return subeAdiGetir(sehir, merkezIlcesiGetir(sehir));
    }

    static GorevliHesabi eskiMerkezHesabiniDuzelt(GorevliHesabi hesap) {
        if (hesap == null
                || !hesap.getSubeAdi().equals(hesap.getSehir() + " Merkez Şube")
                || ilceleriGetir(hesap.getSehir()).contains("Merkez")) {
            return hesap;
        }
        String merkezIlcesi = merkezIlcesiGetir(hesap.getSehir());
        return new GorevliHesabi(
                hesap.getAdSoyad(),
                hesap.getSehir(),
                merkezIlcesi,
                subeAdiGetir(hesap.getSehir(), merkezIlcesi),
                hesap.getTur(),
                hesap.getSicilNo());
    }

    public static void cikisSubesiniDogrula(String sehir, String ilce, Konum islemSubesi) {
        if (islemSubesi == null) {
            throw new IllegalArgumentException("İşlem şubesi boş olamaz.");
        }
        if (!ilceleriGetir(sehir).contains(ilce)
                || !islemSubesi.getSehir().equals(sehir)
                || !islemSubesi.getIlce().equals(ilce)) {
            String cikisSubesi = varisSubesiniBul(sehir, ilce);
            throw new IllegalArgumentException(
                    "Gönderici adresi " + cikisSubesi
                            + " şubesine bağlı. Kargoyu kaydetmek için bu şubeden görevli girişi yapın.");
        }
    }

    private static String merkezIlcesiGetir(String sehir) {
        if (ilceleriGetir(sehir).contains("Merkez")) {
            return "Merkez";
        }
        return switch (sehir) {
            case "Adana" -> "Seyhan";
            case "Ankara" -> "Altındağ";
            case "Antalya" -> "Muratpaşa";
            case "Balıkesir" -> "Karesi";
            case "Bursa" -> "Osmangazi";
            case "Denizli" -> "Merkezefendi";
            case "Diyarbakır" -> "Yenişehir";
            case "Erzurum" -> "Yakutiye";
            case "Eskişehir" -> "Odunpazarı";
            case "Gaziantep" -> "Şahinbey";
            case "Malatya" -> "Battalgazi";
            case "Konya" -> "Selçuklu";
            case "Kayseri" -> "Kocasinan";
            case "Kocaeli" -> "İzmit";
            case "Sakarya" -> "Adapazarı";
            case "Hatay" -> "Antakya";
            case "İzmir" -> "Konak";
            case "Mersin" -> "Akdeniz";
            case "Aydın" -> "Efeler";
            case "Muğla" -> "Menteşe";
            case "Manisa" -> "Şehzadeler";
            case "Ordu" -> "Altınordu";
            case "Samsun" -> "İlkadım";
            case "Van" -> "İpekyolu";
            case "Şanlıurfa" -> "Haliliye";
            case "Tekirdağ" -> "Süleymanpaşa";
            case "İstanbul" -> "Fatih";
            case "Trabzon" -> "Ortahisar";
            default -> {
                if (!ILCELER.containsKey(sehir)) {
                    throw new IllegalArgumentException("İl bulunamadı.");
                }
                yield ilceleriGetir(sehir).get(0);
            }
        };
    }

    private static Map<String, List<String>> ilceleriYukle() {
        Map<String, List<String>> ilceler = new LinkedHashMap<>();
        for (String satir : ILCE_VERILERI.strip().split("\\R")) {
            int ayirac = satir.indexOf('|');
            String sehir = satir.substring(0, ayirac);
            List<String> sehirIlceleri = List.of(satir.substring(ayirac + 1).split(","));
            ilceler.put(sehir, sehirIlceleri);
        }
        return Collections.unmodifiableMap(ilceler);
    }
}