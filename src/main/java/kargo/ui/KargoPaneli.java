package kargo.ui;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import kargo.kargo.KargoDurumu;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoListeleyebilir;
import kargo.kargo.KargoYonetilebilir;
import kargo.kargo.Konum;
import kargo.kargo.TeslimEdilmisKargoException;
import kargo.kargo.KargoBulunamadiException;
import kargo.musteri.Alici;
import kargo.musteri.Gonderici;
import kargo.musteri.MusteriYonetilebilir;

public class KargoPaneli extends JPanel {

    private final KargoYonetilebilir kargoYonetimi;
    private final KargoMusteriKaydedici musteriKaydedici;
    private final KargoGorevlisi gorevli;
    private final KargoKayitPaneli kargoKayitPaneli;

    private final JTextField gondericiAd = new JTextField();
    private final JTextField gondericiTelefon = new JTextField();
    private final JTextField gondericiAdres = new JTextField();
    private final JTextField aliciAd = new JTextField();
    private final JTextField aliciTelefon = new JTextField();
    private final JTextField aliciAdres = new JTextField();
    private final JTextField icerik = new JTextField();

    private final JTextField takipNo = new JTextField();
    private final JComboBox<KargoDurumu> yeniDurum =
            new JComboBox<>(KargoDurumu.guncellenebilirDurumlar());
    private final JTextField sehir = new JTextField();
    private final JTextField ilce = new JTextField();
    private final JTextField subeAdi = new JTextField();
    private final JTextArea aciklama = new JTextArea(3, 20);

    public KargoPaneli(
            KargoYonetilebilir kargoYonetimi,
            KargoListeleyebilir kargoListeleyici,
            MusteriYonetilebilir musteriYonetimi,
            KargoGorevlisi gorevli) {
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
        this.kargoKayitPaneli = new KargoKayitPaneli(kargoListeleyici);

        subeAdi.setText(gorevli.getGorevSubesi().getSubeAdi());
        subeAdi.setEditable(false);

        setLayout(new BorderLayout());
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Kargo Oluştur", olusturmaPaneli());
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
        ekleAlan(panel, c, "Gönderici adres:", gondericiAdres);
        ekleAlan(panel, c, "Alıcı ad soyad:", aliciAd);
        ekleAlan(panel, c, "Alıcı telefon:", aliciTelefon);
        ekleAlan(panel, c, "Alıcı adres:", aliciAdres);
        ekleAlan(panel, c, "Kargo içeriği:", icerik);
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
        ekleAlan(panel, c, "Şehir:", sehir);
        ekleAlan(panel, c, "İlçe:", ilce);
        ekleAlan(panel, c, "İşlem şubesi:", subeAdi);

        JLabel aciklamaEtiketi = new JLabel("Açıklama:");
        c.gridx = 0;
        c.gridy++;
        panel.add(aciklamaEtiketi, c);
        c.gridx = 1;
        aciklama.setLineWrap(true);
        aciklama.setWrapStyleWord(true);
        panel.add(new JScrollPane(aciklama), c);

        JButton guncelle = new JButton("Durumu Güncelle");
        guncelle.addActionListener(e -> durumuGuncelle());
        c.gridx = 1;
        c.gridy++;
        panel.add(guncelle, c);
        return panel;
    }

    private void kargoOlustur() {
        try {
            Gonderici gonderici = musteriKaydedici.gondericiBulVeyaEkle(
                    gondericiAd.getText(),
                    gondericiTelefon.getText(),
                    gondericiAdres.getText());
            Alici alici = musteriKaydedici.aliciBulVeyaEkle(
                    aliciAd.getText(),
                    aliciTelefon.getText(),
                    aliciAdres.getText());
            String takipNumarasi = kargoYonetimi.kargoOlustur(
                    gonderici, alici, icerik.getText(), gorevli);
            kargoKayitPaneli.yenile();
            JOptionPane.showMessageDialog(
                    this,
                    "Kargo oluşturuldu.\nTakip numarası: " + takipNumarasi
                            + "\nTeslim kodu dağıtım görevlisi tarafından gönderilecek.",
                    "Başarılı",
                    JOptionPane.INFORMATION_MESSAGE);
            olusturmaAlanlariniTemizle();
        } catch (RuntimeException e) {
            hataGoster(e.getMessage());
        }
    }

    private void durumuGuncelle() {
        try {
            Konum konum = new Konum(
                    sehir.getText(),
                    ilce.getText(),
                    subeAdi.getText());
            kargoYonetimi.durumVeKonumGuncelle(
                    takipNo.getText(),
                    (KargoDurumu) yeniDurum.getSelectedItem(),
                    konum,
                    aciklama.getText(),
                    gorevli);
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
        gondericiAdres.setText("");
        aliciAd.setText("");
        aliciTelefon.setText("");
        aliciAdres.setText("");
        icerik.setText("");
    }

    private void guncellemeAlanlariniTemizle() {
        takipNo.setText("");
        yeniDurum.setSelectedIndex(0);
        sehir.setText("");
        ilce.setText("");
        aciklama.setText("");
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
        c.gridx = 0;
        c.gridy++;
        panel.add(new JLabel(etiket), c);
        c.gridx = 1;
        panel.add(alan, c);
    }

    private void ekleAlan(
            JPanel panel,
            GridBagConstraints c,
            String etiket,
            JComboBox<?> alan) {
        c.gridx = 0;
        c.gridy++;
        panel.add(new JLabel(etiket), c);
        c.gridx = 1;
        panel.add(alan, c);
    }
}
