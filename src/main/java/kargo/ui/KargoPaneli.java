package kargo.ui;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.HeadlessException;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import kargo.kargo.DagitimGorevlisi;
import kargo.kargo.KargoBulunamadiException;
import kargo.kargo.KargoDurumu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoListeleyebilir;
import kargo.kargo.KargoOzelligi;
import kargo.kargo.KargoYonetilebilir;
import kargo.kargo.Konum;
import kargo.kargo.TeslimEdilmisKargoException;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriYonetilebilir;

public class KargoPaneli extends JPanel {

    private final KargoYonetilebilir kargoYonetimi;
    private final KargoMusteriKaydedici musteriKaydedici;
    private final KargoGorevlisi gorevli;
    private final GorevliHesapDeposu gorevliHesapDeposu;
    private final KargoKayitPaneli kargoKayitPaneli;

    private final JTextField gondericiAd = new JTextField();
    private final JTextField gondericiTelefon = new JTextField();
    private final JComboBox<String> gondericiSehir =
            new JComboBox<>(TurkiyeSubeleri.sehirleriGetir().toArray(String[]::new));
    private final JComboBox<String> gondericiIlce = new JComboBox<>();
    private final JTextField aliciAd = new JTextField();
    private final JTextField aliciTelefon = new JTextField();
    private final JComboBox<String> aliciSehir =
            new JComboBox<>(TurkiyeSubeleri.sehirleriGetir().toArray(String[]::new));
    private final JComboBox<String> aliciIlce = new JComboBox<>();
    private final Map<KargoOzelligi, JCheckBox> ozellikKontrolleri =
            new EnumMap<>(KargoOzelligi.class);

    private final JTextField takipNo = new JTextField();
    private final JComboBox<KargoDurumu> yeniDurum =
            new JComboBox<>(KargoDurumu.guncellenebilirDurumlar());
    private final JComboBox<String> hedefSehir =
            new JComboBox<>(TurkiyeSubeleri.sehirleriGetir().toArray(String[]::new));
    private final JComboBox<String> hedefSube =
            new JComboBox<>();
    private final JLabel hedefSehirEtiketi = new JLabel("Hedef il:");
    private final JLabel hedefSubeEtiketi = new JLabel("Hedef şube:");
    private final JLabel dagitimGorevlisiEtiketi = new JLabel("Dağıtım görevlisi:");
    private final JComboBox<GorevliHesabi> dagitimGorevlisi = new JComboBox<>();

    public KargoPaneli(
            KargoYonetilebilir kargoYonetimi,
            KargoListeleyebilir kargoListeleyici,
            MusteriYonetilebilir musteriYonetimi,
            KargoGorevlisi gorevli) {
        this(kargoYonetimi, kargoListeleyici, musteriYonetimi, gorevli, null);
    }

    public KargoPaneli(
            KargoYonetilebilir kargoYonetimi,
            KargoListeleyebilir kargoListeleyici,
            MusteriYonetilebilir musteriYonetimi,
            KargoGorevlisi gorevli,
            GorevliHesapDeposu gorevliHesapDeposu) {
        if (kargoYonetimi == null) {
            throw new IllegalArgumentException("Kargo yönetimi boş olamaz.");
        }
        if (musteriYonetimi == null) {
            throw new IllegalArgumentException("Müşteri yönetimi boş olamaz.");
        }
        if (kargoListeleyici == null) {
            throw new IllegalArgumentException("Kargo listeleme servisi boş olamaz.");
        }
        if (gorevli == null) {
            throw new IllegalArgumentException("Görevli boş olamaz.");
        }
        this.kargoYonetimi = kargoYonetimi;
        this.musteriKaydedici = new KargoMusteriKaydedici(musteriYonetimi);
        this.gorevli = gorevli;
        this.gorevliHesapDeposu = gorevliHesapDeposu;
        this.kargoKayitPaneli = new KargoKayitPaneli(kargoListeleyici, gorevli);

        hedefSehir.setName("hedef-sehir");
        hedefSube.setName("hedef-sube");
        ilceSecenekleriniYenile(gondericiSehir, gondericiIlce);
        ilceSecenekleriniYenile(aliciSehir, aliciIlce);
        gondericiSehir.addActionListener(
                event -> ilceSecenekleriniYenile(gondericiSehir, gondericiIlce));
        aliciSehir.addActionListener(
                event -> ilceSecenekleriniYenile(aliciSehir, aliciIlce));
        hedefSehir.addActionListener(event -> hedefSubeSecenekleriniYenile());
        yeniDurum.addActionListener(event -> {
            dagitimGorevlileriniYenile();
            hedefKonumAlanlariniYenile();
        });
        hedefSubeSecenekleriniYenile();
        dagitimGorevlileriniYenile();
        hedefKonumAlanlariniYenile();

        setLayout(new BorderLayout());
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Kargo Oluştur", new JScrollPane(olusturmaPaneli()));
        sekmeler.addTab("Durum Güncelle", guncellemePaneli());
        sekmeler.addTab("Kargo Kayıtları", kargoKayitPaneli);
        add(sekmeler, BorderLayout.CENTER);
    }

    private JPanel olusturmaPaneli() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Yeni Kargo"));
        GridBagConstraints c = alanBaslangici();

        ekleAlan(panel, c, "Gönderici ad soyad:", gondericiAd);
        ekleAlan(panel, c, "Gönderici telefon:", gondericiTelefon);
        ekleAlan(panel, c, "Gönderici ili:", gondericiSehir);
        ekleAlan(panel, c, "Gönderici ilçesi:", gondericiIlce);
        ekleAlan(panel, c, "Alıcı ad soyad:", aliciAd);
        ekleAlan(panel, c, "Alıcı telefon:", aliciTelefon);
        ekleAlan(panel, c, "Alıcı ili:", aliciSehir);
        ekleAlan(panel, c, "Alıcı ilçesi:", aliciIlce);
        JPanel ozellikPaneli = new JPanel(new GridLayout(0, 2));
        for (KargoOzelligi ozellik : KargoOzelligi.values()) {
            JCheckBox secim = new JCheckBox(ozellik.toString());
            ozellikKontrolleri.put(ozellik, secim);
            ozellikPaneli.add(secim);
        }
        ekleAlan(panel, c, "Kargo özellikleri:", ozellikPaneli);
        ekleAlan(
                panel,
                c,
                "İşlem şubesi:",
                new JLabel(gorevli.getGorevSubesi().getSubeAdi()));

        JButton olustur = new JButton("Kargo Oluştur");
        olustur.addActionListener(e -> kargoOlustur());
        c.gridx = 1;
        c.gridy++;
        panel.add(olustur, c);
        return panel;
    }

    private JPanel guncellemePaneli() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Kargo Hareketi"));
        GridBagConstraints c = alanBaslangici();

        ekleAlan(panel, c, "Takip numarası:", takipNo);
        ekleAlan(panel, c, "Yeni durum:", yeniDurum);
        ekleAlan(
                panel,
                c,
                "İşlem şubesi:",
                new JLabel(gorevli.getGorevSubesi().getSubeAdi()));
        ekleAlan(panel, c, hedefSehirEtiketi, hedefSehir);
        ekleAlan(panel, c, hedefSubeEtiketi, hedefSube);
        c.gridx = 0;
        c.gridy++;
        panel.add(dagitimGorevlisiEtiketi, c);
        c.gridx = 1;
        panel.add(dagitimGorevlisi, c);

        JButton guncelle = new JButton("Durumu Güncelle");
        guncelle.addActionListener(e -> durumuGuncelle());
        c.gridx = 1;
        c.gridy++;
        panel.add(guncelle, c);
        return panel;
    }

    private void hedefKonumAlanlariniYenile() {
        KargoDurumu durum = (KargoDurumu) yeniDurum.getSelectedItem();
        boolean hedefGerekli = durum == KargoDurumu.SUBEDEN_CIKTI
                || durum == KargoDurumu.DAGITIM_SUBESINE_GIDIYOR;
        hedefSehirEtiketi.setVisible(hedefGerekli);
        hedefSehir.setVisible(hedefGerekli);
        hedefSubeEtiketi.setVisible(hedefGerekli);
        hedefSube.setVisible(hedefGerekli);
        if (hedefSehir.getParent() != null) {
            hedefSehir.getParent().revalidate();
            hedefSehir.getParent().repaint();
        }
    }

    private void hedefSubeSecenekleriniYenile() {
        String sehir = (String) hedefSehir.getSelectedItem();
        hedefSube.removeAllItems();
        for (String ilce : TurkiyeSubeleri.ilceleriGetir(sehir)) {
            hedefSube.addItem(ilce + " Şube");
        }
    }

    private void kargoOlustur() {
        try {
            if (gondericiAd.getText().isBlank()
                    || gondericiTelefon.getText().isBlank()
                    || aliciAd.getText().isBlank()
                    || aliciTelefon.getText().isBlank()) {
                throw new IllegalArgumentException("Gönderici ve alıcı bilgileri boş bırakılamaz.");
            }
            KargoMusteriKaydedici.telefonlarAyniKontrolEt(
                    gondericiTelefon.getText(),
                    aliciTelefon.getText());
            String gondericiSehirDegeri = (String) gondericiSehir.getSelectedItem();
            String gondericiIlceDegeri = (String) gondericiIlce.getSelectedItem();
            String aliciSehirDegeri = (String) aliciSehir.getSelectedItem();
            String aliciIlceDegeri = (String) aliciIlce.getSelectedItem();
            TurkiyeSubeleri.cikisSubesiniDogrula(
                    gondericiSehirDegeri,
                    gondericiIlceDegeri,
                    gorevli.getGorevSubesi());
            String gondericiAdresDegeri =
                    adresOlustur(gondericiSehirDegeri, gondericiIlceDegeri);
            String aliciAdresDegeri =
                    adresOlustur(aliciSehirDegeri, aliciIlceDegeri);
            Konum varisSubesi =
                    ilceKonumunaGoreSubeBul(aliciSehirDegeri, aliciIlceDegeri);
            Gonderici gonderici = musteriKaydedici.gondericiBulVeyaEkle(
                    gondericiAd.getText(),
                    gondericiTelefon.getText(),
                    gondericiAdresDegeri);
            Alici alici = musteriKaydedici.aliciBulVeyaEkle(
                    aliciAd.getText(),
                    aliciTelefon.getText(),
                    aliciAdresDegeri);
            Set<KargoOzelligi> ozellikler = EnumSet.noneOf(KargoOzelligi.class);
            ozellikKontrolleri.forEach((ozellik, kontrol) -> {
                if (kontrol.isSelected()) {
                    ozellikler.add(ozellik);
                }
            });
            String takipNumarasi =
                    kargoYonetimi.kargoOlustur(gonderici, alici, ozellikler, varisSubesi, gorevli);
            kargoKayitPaneli.yenile();
            boolean panoyaKopyalandi = false;
            String kopyalamaHatasi = null;
            try {
                panoyaKopyala(Toolkit.getDefaultToolkit().getSystemClipboard(), takipNumarasi);
                panoyaKopyalandi = true;
            } catch (IllegalStateException | SecurityException | HeadlessException e) {
                kopyalamaHatasi = e.getMessage();
            }
            takipNoGoster(takipNumarasi, panoyaKopyalandi, kopyalamaHatasi);
            olusturmaAlanlariniTemizle();
        } catch (RuntimeException e) {
            hataGoster(e.getMessage());
        }
    }

    private void durumuGuncelle() {
        try {
            KargoDurumu durum = (KargoDurumu) yeniDurum.getSelectedItem();
            GorevliHesabi hesap = (GorevliHesabi) dagitimGorevlisi.getSelectedItem();
            if (durum == KargoDurumu.DAGITIMDA && hesap == null) {
                throw new IllegalArgumentException(
                        "Dağıtıma çıkarmak için bu şubede kayıtlı bir dağıtım görevlisi seçin.");
            }
            DagitimGorevlisi atanacakGorevli = durum == KargoDurumu.DAGITIMDA
                    ? dagitimGorevlisiOlustur(hesap)
                    : null;
            Konum konum = switch (durum) {
                case SUBEDEN_CIKTI, DAGITIM_SUBESINE_GIDIYOR -> {
                    String sehir = (String) hedefSehir.getSelectedItem();
                    String sube = (String) hedefSube.getSelectedItem();
                    if (sehir == null || sube == null) {
                        throw new IllegalArgumentException("Hedef il ve şube seçilmelidir.");
                    }
                    String ilce = sube.substring(0, sube.length() - " Şube".length());
                    yield new Konum(
                            sehir, ilce, TurkiyeSubeleri.subeAdiGetir(sehir, ilce));
                }
                default -> gorevli.getGorevSubesi();
            };
            kargoYonetimi.durumVeKonumGuncelle(
                    takipNo.getText(),
                    durum,
                    konum,
                    durum.toString(),
                    gorevli,
                    atanacakGorevli);
            kargoKayitPaneli.yenile();
            JOptionPane.showMessageDialog(
                    this,
                    "Kargo durumu güncellendi.",
                    "Başarılı",
                    JOptionPane.INFORMATION_MESSAGE);
            guncellemeAlanlariniTemizle();
        } catch (KargoBulunamadiException | TeslimEdilmisKargoException e) {
            hataGoster(e.getMessage());
        } catch (RuntimeException e) {
            hataGoster(e.getMessage());
        }
    }

    private void olusturmaAlanlariniTemizle() {
        gondericiAd.setText("");
        gondericiTelefon.setText("");
        aliciAd.setText("");
        aliciTelefon.setText("");
        ozellikKontrolleri.values().forEach(kontrol -> kontrol.setSelected(false));
    }

    private void guncellemeAlanlariniTemizle() {
        takipNo.setText("");
        yeniDurum.setSelectedIndex(0);
    }

    private void dagitimGorevlileriniYenile() {
        boolean dagitimDurumu = yeniDurum.getSelectedItem() == KargoDurumu.DAGITIMDA;
        dagitimGorevlisiEtiketi.setVisible(dagitimDurumu);
        dagitimGorevlisi.setVisible(dagitimDurumu);
        if (gorevliHesapDeposu == null) {
            dagitimGorevlisi.removeAllItems();
        } else {
            dagitimGorevlisi.removeAllItems();
            for (GorevliHesabi hesap : gorevliHesapDeposu.gorevlileriGetir(
                    gorevli.getGorevSubesi().getSehir(),
                    gorevli.getGorevSubesi().getSubeAdi(),
                    GorevliTuru.DAGITIM_GOREVLISI)) {
                dagitimGorevlisi.addItem(hesap);
            }
        }
        if (dagitimGorevlisi.getParent() != null) {
            dagitimGorevlisi.getParent().revalidate();
            dagitimGorevlisi.getParent().repaint();
        }
    }

    private DagitimGorevlisi dagitimGorevlisiOlustur(GorevliHesabi hesap) {
        Konum sube = new Konum(hesap.getSehir(), hesap.getIlce(), hesap.getSubeAdi());
        return new DagitimGorevlisi(
                hesap.getAdSoyad(), "0000000000", hesap.getSicilNo(), sube);
    }

    private Konum ilceKonumunaGoreSubeBul(String sehirDegeri, String ilceDegeri) {
        if (sehirDegeri == null || sehirDegeri.isBlank()
                || ilceDegeri == null || ilceDegeri.isBlank()) {
            throw new IllegalArgumentException(
                    "İl ve ilçe seçimi boş bırakılamaz.");
        }
        String sube = TurkiyeSubeleri.varisSubesiniBul(sehirDegeri, ilceDegeri);
        return new Konum(
                sehirDegeri,
                TurkiyeSubeleri.ilceyiGetir(sehirDegeri, sube),
                sube);
    }

    private String adresOlustur(String sehir, String ilce) {
        if (sehir == null || sehir.isBlank() || ilce == null || ilce.isBlank()) {
            throw new IllegalArgumentException("İl ve ilçe seçimi boş bırakılamaz.");
        }
        return ilce.trim() + ", " + sehir.trim();
    }

    static void panoyaKopyala(Clipboard panoya, String takipNumarasi) {
        if (panoya == null || takipNumarasi == null || takipNumarasi.isBlank()) {
            throw new IllegalArgumentException("Pano ve takip numarası boş olamaz.");
        }
        panoya.setContents(new StringSelection(takipNumarasi), null);
        try {
            Transferable icerik = panoya.getContents(null);
            if (icerik == null
                    || !icerik.isDataFlavorSupported(DataFlavor.stringFlavor)
                    || !takipNumarasi.equals(icerik.getTransferData(DataFlavor.stringFlavor))) {
                throw new IllegalStateException("Pano içeriği takip numarasıyla eşleşmedi.");
            }
        } catch (UnsupportedFlavorException | IOException e) {
            throw new IllegalStateException("Panodaki takip numarası doğrulanamadı.", e);
        }
    }

    private void takipNoGoster(
            String takipNumarasi,
            boolean panoyaKopyalandi,
            String kopyalamaHatasi) {
        JTextField kopyalanabilirTakipNo = new JTextField(takipNumarasi, 24);
        kopyalanabilirTakipNo.setEditable(true);
        kopyalanabilirTakipNo.selectAll();
        JLabel kopyalamaDurumu = new JLabel(" ");
        JButton kopyala = new JButton("Takip Kodunu Kopyala");
        kopyala.addActionListener(event -> {
            try {
                panoyaKopyala(
                        Toolkit.getDefaultToolkit().getSystemClipboard(), takipNumarasi);
                kopyalamaDurumu.setText("Takip kodu panoya kopyalandı.");
                JOptionPane.showMessageDialog(
                        this,
                        "Takip kodu panoya kopyalandı.",
                        "Kopyalandı",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalStateException | SecurityException | HeadlessException e) {
                kopyalamaDurumu.setText("Panoya kopyalanamadı: " + e.getMessage());
                hataGoster("Takip kodu panoya kopyalanamadı: " + e.getMessage());
            }
        });
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(new JLabel("Kargo oluşturuldu. Takip kodu:"), BorderLayout.NORTH);
        panel.add(kopyalanabilirTakipNo, BorderLayout.CENTER);
        JPanel alt = new JPanel(new BorderLayout(8, 0));
        alt.add(kopyalamaDurumu, BorderLayout.CENTER);
        alt.add(kopyala, BorderLayout.EAST);
        panel.add(alt, BorderLayout.SOUTH);
        if (!panoyaKopyalandi && kopyalamaHatasi != null) {
            kopyalamaDurumu.setToolTipText("İlk kopyalama başarısız: " + kopyalamaHatasi);
        }
        JOptionPane.showMessageDialog(
                this, panel, "Kargo oluşturuldu", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void ilceSecenekleriniYenile(
            JComboBox<String> sehirSecimi,
            JComboBox<String> ilceSecimi) {
        String secilenSehir = (String) sehirSecimi.getSelectedItem();
        ilceSecimi.removeAllItems();
        for (String ilceAdi : TurkiyeSubeleri.ilceleriGetir(secilenSehir)) {
            ilceSecimi.addItem(ilceAdi);
        }
    }

    private void hataGoster(String mesaj) {
        JOptionPane.showMessageDialog(
                this,
                mesaj,
                "Hata",
                JOptionPane.ERROR_MESSAGE);
    }

    private GridBagConstraints alanBaslangici() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.gridx = 1;
        c.gridy = -1;
        return c;
    }

    private void ekleAlan(
            JPanel panel,
            GridBagConstraints c,
            String etiket,
            javax.swing.JComponent alan) {
        ekleAlan(panel, c, new JLabel(etiket), alan);
    }

    private void ekleAlan(
            JPanel panel,
            GridBagConstraints c,
            JLabel etiket,
            javax.swing.JComponent alan) {
        c.gridx = 0;
        c.gridy++;
        panel.add(etiket, c);
        c.gridx = 1;
        panel.add(alan, c);
    }

    private void ekleAlan(
            JPanel panel,
            GridBagConstraints c,
            String etiket,
            JComboBox<?> alan) {
        ekleAlan(panel, c, new JLabel(etiket), alan);
    }
}
