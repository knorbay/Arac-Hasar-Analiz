package tr.bmt209.ui;

import tr.bmt209.model.hasar.*;
import tr.bmt209.service.HasarServisi;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.exception.KayitBulunamadiException;
import tr.bmt209.util.TarihAraci;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Grafik arayüzde hasar kayıtlarını yönetir.
public class HasarPaneli extends JPanel {

    private final KayitMerkezi merkez =
            KayitMerkezi.getInstance();

    private final HasarServisi servis =
            new HasarServisi();

    private final JTextField aracIdAlani =
            new JTextField(8);

    private final JComboBox<HasarTuru> turSecimi =
            new JComboBox<>(HasarTuru.values());

    private final JLabel durumEtiketi =
            new JLabel("Araç ID giriniz.");

    private final DefaultTableModel tabloModeli =
            new DefaultTableModel(
                    new String[]{
                            "Kayıt ID", "Parça", "Tür",
                            "Durum", "Tarih", "Maliyet (TL)",
                            "Ödeme"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public HasarPaneli() {

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15
        ));

        JPanel ustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton listeleButonu = new JButton("Hasarları listele");
        JButton ekleButonu = new JButton("Yeni hasar ekle");

        ustPanel.add(new JLabel("Araç ID:"));
        ustPanel.add(aracIdAlani);
        ustPanel.add(listeleButonu);
        ustPanel.add(new JLabel("Hasar türü:"));
        ustPanel.add(turSecimi);
        ustPanel.add(ekleButonu);

        JTable tablo = new JTable(tabloModeli);

        tablo.setRowHeight(25);
        tablo.setFillsViewportHeight(true);

        add(ustPanel, BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);
        add(durumEtiketi, BorderLayout.SOUTH);

        listeleButonu.addActionListener(e -> yenile());
        ekleButonu.addActionListener(e -> hasarEkle());
    }

    // Seçilen aracın hasar geçmişini gösterir.
    public void yenile() {

        tabloModeli.setRowCount(0);

        if (aracIdAlani.getText().isBlank()) {
            durumEtiketi.setText("Araç ID giriniz.");
            return;
        }

        try {
            long aracId = idOku(aracIdAlani);

            for (Hasar hasar : servis.hasarGecmisi(aracId)) {

                tabloModeli.addRow(new Object[]{
                        hasar.getKayitId(),
                        hasar.getParca(),
                        hasar.tur(),
                        hasar.getDurum(),
                        TarihAraci.formatla(hasar.getTarih()),
                        hasar.toplamMaliyet().toPlainString(),
                        hasar.isOdendi() ? "Ödendi" : "Ödenmedi"
                });
            }

            durumEtiketi.setText(
                    "Toplam hasar: " + tabloModeli.getRowCount()
                            + " | Güncel maliyet: "
                            + servis.guncelMaliyet(aracId)
                            + " TL"
            );

        } catch (KayitBulunamadiException |
                 IllegalArgumentException e) {

            durumEtiketi.setText(e.getMessage());
        }
    }

    private void hasarEkle() {

        try {
            long aracId = idOku(aracIdAlani);

            if (!merkez.aracVarMi(aracId)) {
                throw new IllegalArgumentException(
                        "Araç bulunamadı."
                );
            }

            HasarTuru tur =
                    (HasarTuru) turSecimi.getSelectedItem();

            JTextField kayitId = new JTextField();

            JComboBox<String> parca = new JComboBox<>(
                    new String[]{
                            "Kaput", "Ön tampon", "Arka tampon",
                            "Sol kapı", "Sağ kapı", "Çamurluk",
                            "Tavan", "Motor", "Fren sistemi",
                            "Şasi"
                    }
            );

            parca.setEditable(true);

            JTextField tarih = new JTextField(
                    TarihAraci.formatla(LocalDate.now())
            );

            JTextField saat = new JTextField("0");
            JTextField ucret = new JTextField("0");
            JTextField bedel1 = new JTextField("0");
            JTextField bedel2 = new JTextField("0");

            JCheckBox odendi = new JCheckBox("Ödendi");
            JCheckBox sasi = new JCheckBox("Şasi hasarı var");

            JPanel form = new JPanel(
                    new GridLayout(0, 2, 8, 8)
            );

            form.add(new JLabel("Hasar kayıt ID:"));
            form.add(kayitId);

            form.add(new JLabel("Parça:"));
            form.add(parca);

            form.add(new JLabel("Tarih (GG.AA.YYYY):"));
            form.add(tarih);

            form.add(new JLabel("İşçilik saati:"));
            form.add(saat);

            form.add(new JLabel("Saatlik ücret:"));
            form.add(ucret);

            // Seçilen hasar türüne göre maliyet giriş alanlarını oluşturur.
            switch (tur) {

                case BOYA -> {
                    form.add(new JLabel("Boya bedeli:"));
                    form.add(bedel1);
                }

                case DEGISIM -> {
                    form.add(new JLabel("Boya bedeli:"));
                    form.add(bedel1);

                    form.add(new JLabel("Yeni parça bedeli:"));
                    form.add(bedel2);
                }

                case MEKANIK -> {
                    form.add(new JLabel("Parça bedeli:"));
                    form.add(bedel1);

                    form.add(new JLabel("Sarf malzeme bedeli:"));
                    form.add(bedel2);
                }

                case YAPISAL -> {
                    form.add(new JLabel("Onarım malzeme bedeli:"));
                    form.add(bedel1);

                    form.add(new JLabel("Ölçüm bedeli:"));
                    form.add(bedel2);

                    form.add(new JLabel("Şasi durumu:"));
                    form.add(sasi);
                }
            }

            form.add(new JLabel("Ödeme durumu:"));
            form.add(odendi);

            int secim = JOptionPane.showConfirmDialog(
                    this, form, "Yeni hasar - " + tur,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (secim != JOptionPane.OK_OPTION) {
                return;
            }

            long id = idOku(kayitId);

            String parcaAdi = parca.getEditor()
                    .getItem().toString().trim();

            LocalDate hasarTarihi =
                    TarihAraci.tariheCevir(tarih.getText());

            BigDecimal iscilikSaati = paraOku(saat);
            BigDecimal saatlikUcret = paraOku(ucret);

            Hasar hasar = switch (tur) {

                case BOYA -> new BoyaHasari(
                        id, aracId, parcaAdi,
                        ParcaDurumu.BOYALI, hasarTarihi,
                        paraOku(bedel1),
                        iscilikSaati, saatlikUcret
                );

                case DEGISIM -> new ParcaDegisimi(
                        id, aracId, parcaAdi,
                        ParcaDurumu.DEGISEN, hasarTarihi,
                        paraOku(bedel1),
                        iscilikSaati, saatlikUcret,
                        paraOku(bedel2)
                );

                case MEKANIK -> new MekanikHasar(
                        id, aracId, parcaAdi,
                        ParcaDurumu.HASARLI, hasarTarihi,
                        paraOku(bedel1), paraOku(bedel2),
                        iscilikSaati, saatlikUcret
                );

                case YAPISAL -> new YapisalHasar(
                        id, aracId, parcaAdi,
                        ParcaDurumu.HASARLI, hasarTarihi,
                        paraOku(bedel1), paraOku(bedel2),
                        iscilikSaati, saatlikUcret,
                        sasi.isSelected()
                );
            };

            hasar.setOdendi(odendi.isSelected());

            servis.hasarEkle(hasar);

            yenile();

            JOptionPane.showMessageDialog(
                    this, "Hasar başarıyla kaydedildi."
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

    private long idOku(JTextField alan) {

        long id = Long.parseLong(alan.getText().trim());

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID pozitif olmalıdır."
            );
        }

        return id;
    }

    private BigDecimal paraOku(JTextField alan) {

        BigDecimal tutar = new BigDecimal(
                alan.getText().trim().replace(",", ".")
        );

        if (tutar.signum() < 0) {
            throw new IllegalArgumentException(
                    "Değer negatif olamaz."
            );
        }

        return tutar;
    }
}
