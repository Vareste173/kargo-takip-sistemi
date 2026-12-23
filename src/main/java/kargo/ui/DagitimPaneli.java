package kargo.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.UIManager;

import kargo.kargo.Kargo;
import kargo.kargo.KargoGorevlisi;
import kargo.kargo.KargoYonetilebilir;

public class DagitimPaneli extends JPanel {

    private static final long serialVersionUID = 1L;

    private final KargoYonetilebilir kargoYonetimi;
    private final KargoGorevlisi gorevli;
    private final JPanel satirlar = new JPanel();
    private Kargo secilenKargo;
    private JPanel secilenSatir;
    private boolean dagitimKargosuYok;
    private boolean bosUyarisiGosterildi;

    public DagitimPaneli(KargoYonetilebilir kargoYonetimi, KargoGorevlisi gorevli) {
        if (kargoYonetimi == null || gorevli == null) {
            throw new IllegalArgumentException("Kargo yönetimi ve görevli boş olamaz.");
        }
        this.kargoYonetimi = kargoYonetimi;
        this.gorevli = gorevli;

        setLayout(new BorderLayout(8, 8));
        satirlar.setLayout(new BoxLayout(satirlar, BoxLayout.Y_AXIS));
        add(new JScrollPane(satirlar), BorderLayout.CENTER);

        JButton teslimKoduGir = new JButton("Teslim Kodu Gir");
        teslimKoduGir.addActionListener(e -> teslimKoduGir());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.LEFT));
        alt.add(teslimKoduGir);
        add(alt, BorderLayout.SOUTH);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (dagitimKargosuYok && !bosUyarisiGosterildi) {
                    bosUyarisiGosterildi = true;
                    JOptionPane.showMessageDialog(
                            DagitimPaneli.this,
                            "Şubenizde dağıtıma atanmış kargo bulunmuyor.",
                            "Dağıtım kargosu yok",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        yenile();
    }

    private void teslimKoduGonder(Kargo kargo) {
        try {
            kargoYonetimi.teslimKoduOlustur(kargo.getTakipNo(), gorevli);
            yenile();
            JOptionPane.showMessageDialog(
                    this,
                    "Teslim kodu müşteriye gönderildi.",
                    "Başarılı",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void teslimKoduGir() {
        if (secilenKargo == null) {
            JOptionPane.showMessageDialog(
                    this, "Lütfen bir kargo seçin.", "Hata",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!secilenKargo.teslimKoduGonderildiMi()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Önce teslim kodunu gönderin.",
                    "Hata",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField teslimKodu = new JTextField(8);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Teslim kodu:"));
        form.add(teslimKodu);

        JDialog dialog = new JDialog(
                JOptionPane.getFrameForComponent(this), "Teslim Kodu Gir", true);
        JPanel içerik = new JPanel(new BorderLayout(8, 8));
        içerik.add(form, BorderLayout.CENTER);
        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton teslimEt = new JButton("Teslim Et");
        JButton teslimEdilemedi = new JButton("Teslim Edilemedi");
        butonlar.add(teslimEt);
        butonlar.add(teslimEdilemedi);
        içerik.add(butonlar, BorderLayout.SOUTH);
        dialog.setContentPane(içerik);

        teslimEt.addActionListener(e -> {
            try {
                kargoYonetimi.teslimEt(
                        secilenKargo.getTakipNo(), teslimKodu.getText(), gorevli);
                dialog.dispose();
                yenile();
                JOptionPane.showMessageDialog(
                        this,
                        "Kargo müşteriye teslim edildi.",
                        "Başarılı",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        dialog, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        teslimEdilemedi.addActionListener(e -> {
            try {
                kargoYonetimi.teslimEdilemedi(secilenKargo.getTakipNo(), gorevli);
                dialog.dispose();
                yenile();
                JOptionPane.showMessageDialog(
                        this,
                        "Kargo şubeye döndü.",
                        "Başarılı",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        dialog, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void yenile() {
        String oncekiTakipNo = secilenKargo == null
                ? null : secilenKargo.getTakipNo();
        satirlar.removeAll();
        secilenKargo = null;
        secilenSatir = null;

        List<Kargo> kargolar = kargoYonetimi.dagitimKargolariGetir(gorevli);
        dagitimKargosuYok = kargolar.isEmpty();
        if (kargolar.isEmpty()) {
            JLabel bosMesaj = new JLabel("Bugün dağıtılacak kargo yoktur.");
            bosMesaj.setAlignmentX(Component.CENTER_ALIGNMENT);
            satirlar.add(bosMesaj);
        }
        for (Kargo kargo : kargolar) {
            JPanel satir = kargoSatiri(kargo);
            satirlar.add(satir);
            if (kargo.getTakipNo().equals(oncekiTakipNo)) {
                satirSec(kargo, satir);
            }
        }

        satirlar.revalidate();
        satirlar.repaint();
    }

    private JPanel kargoSatiri(Kargo kargo) {
        JPanel satir = new JPanel(new BorderLayout(8, 8));
        satir.setOpaque(true);
        satir.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        satir.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detay = new JLabel("<html>"
                + kargo.getAlici().getAdSoyad()
                + " | " + kargo.getAlici().getTelefon()
                + " | " + kargo.getAlici().getTeslimAdresi()
                + "</html>");
        satir.add(detay, BorderLayout.CENTER);

        JButton koduGonder = new JButton(
                kargo.teslimKoduGonderildiMi()
                        ? "Kod Gönderildi" : "Teslim Kodunu Gönder");
        koduGonder.setEnabled(!kargo.teslimKoduGonderildiMi());
        koduGonder.addActionListener(e -> teslimKoduGonder(kargo));
        satir.add(koduGonder, BorderLayout.EAST);

        MouseAdapter secim = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                satirSec(kargo, satir);
            }
        };
        satir.addMouseListener(secim);
        detay.addMouseListener(secim);
        return satir;
    }

    private void satirSec(Kargo kargo, JPanel satir) {
        if (secilenSatir != null) {
            secilenSatir.setBackground(null);
        }
        secilenKargo = kargo;
        secilenSatir = satir;
        Color secimRengi = UIManager.getColor("List.selectionBackground");
        secilenSatir.setBackground(secimRengi == null ? Color.LIGHT_GRAY : secimRengi);
    }
}
