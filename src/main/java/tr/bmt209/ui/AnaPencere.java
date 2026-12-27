package tr.bmt209.ui;

import tr.bmt209.io.OtomatikKayitThread;
import tr.bmt209.io.JsonDosya;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.ExecutionException;

// Uygulamanın grafik arayüzünü bir arada tutar.
public class AnaPencere extends JFrame {

    private OtomatikKayitThread otomatikKayit;
    private final JsonDosya jsonDosya;
    private boolean kapanisBekliyor;

    private final AracPaneli aracPaneli =
            new AracPaneli();

    private final HasarPaneli hasarPaneli =
            new HasarPaneli();

    private final EkspertizPaneli ekspertizPaneli =
            new EkspertizPaneli();

    private final SonucPaneli sonucPaneli =
            new SonucPaneli();

    private final JTabbedPane sekmeler =
            new JTabbedPane();

    private final JButton kaydetButonu =
            new JButton("Kayıtları kaydet");

    private final JLabel durumEtiketi =
            new JLabel("Otomatik kayıt aktif (30 saniye)");

    private boolean islemSuruyor;

    public AnaPencere(OtomatikKayitThread otomatikKayit,
                      JsonDosya jsonDosya) {

        super("Araç Hasar Analizi ve Değer Kaybı Sistemi");

        this.otomatikKayit = otomatikKayit;
        this.jsonDosya = jsonDosya;

        setLayout(new BorderLayout());

        sekmeler.addTab("Araç İşlemleri", aracPaneli);
        sekmeler.addTab("Hasar İşlemleri", hasarPaneli);
        sekmeler.addTab("Ekspertiz", ekspertizPaneli);
        sekmeler.addTab("Analiz ve Sonuçlar", sonucPaneli);

        add(sekmeler, BorderLayout.CENTER);

        JPanel altPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        altPanel.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );

        altPanel.add(durumEtiketi, BorderLayout.CENTER);
        altPanel.add(kaydetButonu, BorderLayout.EAST);

        add(altPanel, BorderLayout.SOUTH);

        kaydetButonu.addActionListener(e -> kaydet(false));

        // Sekmeler arasında geçiş yapılırken güncel kayıtların gösterilmesini sağlar.
        sekmeler.addChangeListener(e -> {

            if (sekmeler.getSelectedComponent() == hasarPaneli) {
                hasarPaneli.yenile();

            } else if (sekmeler.getSelectedComponent()
                    == ekspertizPaneli) {
                ekspertizPaneli.yenile();

            } else if (sekmeler.getSelectedComponent()
                    == sonucPaneli) {
                sonucPaneli.yenile();
            }
        });

        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE
        );

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                kaydet(true);
            }
        });
    }

    // Dosya işlemleri sırasında arayüzün donmasını önler.
    private void kaydet(boolean kapanis) {

        if (islemSuruyor) {

            if (kapanis && isEnabled()) {
                kapanisBekliyor = true;

                durumEtiketi.setText(
                        "Kayıt tamamlanınca program kapanacak."
                );
            }

            return;
        }

        islemSuruyor = true;
        kaydetButonu.setEnabled(false);

        if (kapanis) {
            setEnabled(false);
        }

        durumEtiketi.setText(
                kapanis
                        ? "Kayıtlar kaydediliyor, kapatılıyor..."
                        : "Kayıtlar kaydediliyor..."
        );

        OtomatikKayitThread kayit = otomatikKayit;

        SwingWorker<Void, Void> worker =
                new SwingWorker<>() {

                    // Son kayıt işleminden önce otomatik kayıt thread'inin tamamen durmasını bekler.
                    @Override
                    protected Void doInBackground() throws Exception {

                        boolean kesildi = false;

                        try {
                            if (kapanis) {

                                kayit.durdur();

                                // Thread tamamen bitmeden son kaydı alma.
                                while (true) {
                                    try {
                                        kayit.join();
                                        break;

                                    } catch (InterruptedException e) {
                                        kesildi = true;
                                    }
                                }
                            }

                            kayit.kaydet();

                            return null;

                        } finally {

                            if (kesildi) {
                                Thread.currentThread().interrupt();
                            }
                        }
                    }

                    @Override
                    protected void done() {

                        boolean basarili = false;

                        try {
                            get();

                            basarili = true;

                            durumEtiketi.setText(
                                    "Kayıtlar başarıyla kaydedildi."
                            );

                            if (kapanis) {
                                dispose();
                            }

                        } catch (InterruptedException e) {

                            Thread.currentThread().interrupt();
                            kayitHatasi(e, kapanis);

                        } catch (ExecutionException e) {

                            kayitHatasi(e.getCause(), kapanis);

                        } finally {

                            boolean kapat = basarili
                                    && !kapanis
                                    && kapanisBekliyor;

                            kapanisBekliyor = false;
                            islemSuruyor = false;

                            if (isDisplayable()) {

                                setEnabled(true);
                                kaydetButonu.setEnabled(true);

                                if (kapat) {
                                    kaydet(true);
                                }
                            }
                        }
                    }
                };

        worker.execute();
    }

    // Kayıt başarısız olduğunda veri kaybını önlemek için pencereyi açık tutar.
    private void kayitHatasi(Throwable hata,
                             boolean kapanis) {

        // Kapanış başarısızsa otomatik kaydı yeniden başlat.
        if (kapanis && !otomatikKayit.isAlive()) {

            otomatikKayit =
                    new OtomatikKayitThread(jsonDosya);

            otomatikKayit.start();
        }

        setEnabled(true);

        durumEtiketi.setText(
                "Kayıt başarısız. Tekrar deneyiniz."
        );

        JOptionPane.showMessageDialog(
                this,
                "Kayıt hatası: " + hata.getMessage()
                        + (kapanis
                        ? "\nProgram kapatılmadı."
                        : ""),
                "Dosya hatası",
                JOptionPane.ERROR_MESSAGE
        );
    }

}
