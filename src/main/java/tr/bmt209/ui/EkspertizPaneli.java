package tr.bmt209.ui;

import tr.bmt209.model.Ekspertiz;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.service.EkspertizServisi;
import tr.bmt209.exception.KayitBulunamadiException;
import tr.bmt209.util.TarihAraci;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Ekspertiz kayıtlarının grafik arayüzünü yönetir.
public class EkspertizPaneli extends JPanel {

    private final KayitMerkezi merkez =
            KayitMerkezi.getInstance();

    private final EkspertizServisi servis =
            new EkspertizServisi();

    private final JTextField kayitIdAlani =
            new JTextField();

    private final JTextField aracIdAlani =
            new JTextField();

    private final JTextField tarihAlani =
            new JTextField(
                    TarihAraci.formatla(LocalDate.now())
            );

    private final JTextField uzmanAlani =
            new JTextField();

    private final JTextArea sonucAlani =
            new JTextArea(3, 20);

    private final JLabel durumEtiketi =
            new JLabel("Ekspertiz bilgilerini giriniz.");

    private final DefaultTableModel tabloModeli =
            new DefaultTableModel(
                    new String[]{
                            "Kayıt ID", "Araç ID",
                            "Tarih", "Uzman", "Sonuç"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable tablo = new JTable(tabloModeli);

    public EkspertizPaneli() {

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15
        ));

        JPanel form = new JPanel(
                new GridLayout(0, 2, 8, 8)
        );

        form.add(new JLabel("Ekspertiz kayıt ID:"));
        form.add(kayitIdAlani);

        form.add(new JLabel("Araç ID:"));
        form.add(aracIdAlani);

        form.add(new JLabel("Tarih (GG.AA.YYYY):"));
        form.add(tarihAlani);

        form.add(new JLabel("Uzman adı:"));
        form.add(uzmanAlani);

        sonucAlani.setLineWrap(true);
        sonucAlani.setWrapStyleWord(true);

        form.add(new JLabel("Ekspertiz sonucu:"));
        form.add(new JScrollPane(sonucAlani));

        JButton kaydetButonu =
                new JButton("Kaydet / Güncelle");

        JButton temizleButonu =
                new JButton("Temizle");

        JButton yenileButonu =
                new JButton("Listeyi yenile");

        JPanel butonlar = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        butonlar.add(kaydetButonu);
        butonlar.add(temizleButonu);
        butonlar.add(yenileButonu);

        JPanel ustPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        ustPanel.add(form, BorderLayout.CENTER);
        ustPanel.add(butonlar, BorderLayout.SOUTH);

        tablo.setRowHeight(25);
        tablo.setFillsViewportHeight(true);
        tablo.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(ustPanel, BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);
        add(durumEtiketi, BorderLayout.SOUTH);

        kaydetButonu.addActionListener(e -> kaydet());
        temizleButonu.addActionListener(e -> temizle());
        yenileButonu.addActionListener(e -> yenile());

        tablo.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        seciliKaydiGetir();
                    }
                });

        yenile();
    }

    // Yeni kayıt oluşturur veya mevcut kaydı günceller.
    private void kaydet() {

        try {
            long kayitId = idOku(kayitIdAlani);
            long aracId = idOku(aracIdAlani);

            if (!merkez.aracVarMi(aracId)) {
                throw new KayitBulunamadiException(
                        "Araç bulunamadı."
                );
            }

            LocalDate tarih = TarihAraci.tariheCevir(
                    tarihAlani.getText()
            );

            Ekspertiz eski =
                    merkez.ekspertizAra(kayitId);

            Ekspertiz yeni = new Ekspertiz(
                    kayitId,
                    aracId,
                    tarih,
                    uzmanAlani.getText(),
                    sonucAlani.getText()
            );

            // Mevcut ekspertiz kaydını çoğaltmadan aynı kayıt kimliği üzerinden günceller.
            if (eski == null) {

                servis.ekspertizEkle(yeni);

            } else {

                int cevap = JOptionPane.showConfirmDialog(
                        this,
                        "Mevcut kayıt güncellensin mi?",
                        "Güncelleme",
                        JOptionPane.YES_NO_OPTION
                );

                if (cevap != JOptionPane.YES_OPTION) {
                    return;
                }

                servis.ekspertizGuncelle(yeni);
            }

            temizle();
            yenile();

            JOptionPane.showMessageDialog(
                    this,
                    eski == null
                            ? "Ekspertiz kaydedildi."
                            : "Ekspertiz güncellendi."
            );

        } catch (KayitBulunamadiException |
                 IllegalArgumentException |
                 DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Hatalı giriş",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Ekspertiz kayıtlarını tabloya aktarır.
    public void yenile() {

        tabloModeli.setRowCount(0);

        for (Ekspertiz ekspertiz :
                servis.ekspertizleriListele()) {

            tabloModeli.addRow(new Object[]{
                    ekspertiz.getKayitId(),
                    ekspertiz.getAracId(),
                    TarihAraci.formatla(ekspertiz.getTarih()),
                    ekspertiz.getUzmanAdi(),
                    ekspertiz.getSonuc()
            });
        }

        durumEtiketi.setText(
                "Toplam ekspertiz: "
                        + tabloModeli.getRowCount()
        );
    }

    // Tablodan seçilen kaydı forma getirir.
    private void seciliKaydiGetir() {

        int satir = tablo.getSelectedRow();

        if (satir == -1) {
            return;
        }

        int modelSatiri =
                tablo.convertRowIndexToModel(satir);

        kayitIdAlani.setText(
                tabloModeli.getValueAt(modelSatiri, 0).toString()
        );

        aracIdAlani.setText(
                tabloModeli.getValueAt(modelSatiri, 1).toString()
        );

        tarihAlani.setText(
                tabloModeli.getValueAt(modelSatiri, 2).toString()
        );

        uzmanAlani.setText(
                tabloModeli.getValueAt(modelSatiri, 3).toString()
        );

        sonucAlani.setText(
                tabloModeli.getValueAt(modelSatiri, 4).toString()
        );
    }

    private void temizle() {

        tablo.clearSelection();

        kayitIdAlani.setText("");
        aracIdAlani.setText("");

        tarihAlani.setText(
                TarihAraci.formatla(LocalDate.now())
        );

        uzmanAlani.setText("");
        sonucAlani.setText("");
    }

    private long idOku(JTextField alan) {

        long id = Long.parseLong(
                alan.getText().trim()
        );

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID pozitif olmalıdır."
            );
        }

        return id;
    }
}
