package tr.bmt209.app;

import tr.bmt209.ui.AnaPencere;
import tr.bmt209.io.JsonDosya;
import tr.bmt209.io.KayitYukleyici;
import tr.bmt209.io.OtomatikKayitThread;
import tr.bmt209.exception.KayitBulunamadiException;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import java.util.Scanner;
import java.nio.file.Path;
import java.io.IOException;

// Programın başlangıç noktası.
public class Main {

    // Uygulamayı başlatır ve yaşam döngüsünü yönetir.
    public static void main(String[] args) {

        boolean gui = args.length > 0
                && "--gui".equalsIgnoreCase(args[0]);

        JsonDosya jsonDosya = new JsonDosya(
                Path.of("data", "kayitlar.json")
        );

        try {
            KayitYukleyici.yukle(jsonDosya);

        } catch (IOException |
                 KayitBulunamadiException |
                 RuntimeException e) {

            String mesaj = "Kayıtlar yüklenemedi: "
                    + e.getMessage();

            System.err.println(mesaj);

            if (gui) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(
                                null,
                                mesaj,
                                "Başlatma hatası",
                                JOptionPane.ERROR_MESSAGE
                        )
                );
            }

            return;
        }

        // Kayıtlar yüklendikten sonra thread oluşturulur.
        OtomatikKayitThread otomatikKayit =
                new OtomatikKayitThread(jsonDosya);

        if (gui) {

            SwingUtilities.invokeLater(() -> {

                AnaPencere pencere =
                        new AnaPencere(otomatikKayit, jsonDosya);

                otomatikKayit.start();

                pencere.setVisible(true);
            });

            return;
        }

        otomatikKayit.start();

        try (Scanner scanner = new Scanner(System.in)) {

            AnaMenu menu = new AnaMenu(scanner);

            menu.baslat();

        } finally {

            otomatikKayit.durdur();

            try {
                otomatikKayit.join();
                otomatikKayit.kaydet();

                System.out.println("Kayıtlar kaydedildi.");

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                System.err.println(
                        "Kapanış kesintiye uğradı."
                );

            } catch (IOException | RuntimeException e) {

                System.err.println(
                        "Son kayıt başarısız: "
                                + e.getMessage()
                );
            }
        }
    }
}
