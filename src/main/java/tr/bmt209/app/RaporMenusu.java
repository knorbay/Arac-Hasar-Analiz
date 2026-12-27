package tr.bmt209.app;

import tr.bmt209.model.Arac;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.service.AnalizRaporu;
import tr.bmt209.io.JsonDosya;
import tr.bmt209.io.RaporGorevi;
import tr.bmt209.util.GirisAraci;
import tr.bmt209.exception.KayitBulunamadiException;

import java.util.Scanner;
import java.nio.file.Path;
import java.io.IOException;
import java.io.File;

// Konsoldaki rapor işlemlerini yönetir.
public class RaporMenusu {

    private final GirisAraci giris;

    private final KayitMerkezi merkez =
            KayitMerkezi.getInstance();

    // Rapor menüsünün giriş aracını başlatır.
    public RaporMenusu(Scanner scanner) {
        this.giris = new GirisAraci(scanner);
    }

    // Rapor menüsündeki işlemleri yönetir.
    public void raporIslemleri() {

        System.out.println("1. Rapor oluştur ve görüntüle");
        System.out.println("2. Rapor oluştur ve kaydet");
        System.out.println("3. Kayıtlı raporu aç");
        System.out.println("0. Geri dön");

        int secim = giris.tamSayiOku(
                "Seçiminiz: ", 0, 3
        );

        try {

            switch (secim) {
                case 1 -> raporGoster();
                case 2 -> raporKaydet();
                case 3 -> kayitliRaporAc();
                case 0 -> {
                    return;
                }
            }

        } catch (KayitBulunamadiException e) {

            System.out.println(e.getMessage());

        } catch (IOException e) {

            System.out.println(
                    "Dosya işleminde hata: " + e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            System.out.println(e.getMessage());
        }
    }

    // Derin kopyadaki aracı ID üzerinden bulur.
    private Arac aracBul(JsonDosya.Kayitlar kayitlar,
                         long aracId)
            throws KayitBulunamadiException {

        return kayitlar.araclar().stream()
                .filter(a -> a.getAracId() == aracId)
                .findFirst()
                .orElseThrow(() ->
                        new KayitBulunamadiException(
                                "Araç bulunamadı."
                        )
                );
    }

    // Güncel kayıtların derin kopyasından analiz raporu oluşturur.
    private AnalizRaporu raporHazirla(long aracId)
            throws KayitBulunamadiException {

        JsonDosya.Kayitlar kayitlar =
                merkez.anlikGoruntuAl();

        Arac arac = aracBul(kayitlar, aracId);

        return new AnalizRaporu(
                arac,
                kayitlar.hasarlar(),
                kayitlar.ekspertizler()
        );
    }

    // Seçilen raporu konsolda görüntüler.
    private void raporGoster()
            throws KayitBulunamadiException {

        long aracId = giris.idOku("Araç ID: ");

        AnalizRaporu rapor = raporHazirla(aracId);

        boolean detayli = giris.evetMi(
                "Detaylı rapor gösterilsin mi? (E/H): "
        );

        System.out.println(
                rapor.raporOlustur(detayli)
        );
    }

    // Rapor oluşturma ve kaydetme görevini ayrı thread'de çalıştırır.
    private void raporKaydet()
            throws KayitBulunamadiException, IOException {

        long aracId = giris.idOku("Araç ID: ");

        JsonDosya.Kayitlar kayitlar =
                merkez.anlikGoruntuAl();

        Arac arac = aracBul(kayitlar, aracId);

        Path hedef = raporYolu(aracId);

        RaporGorevi gorev = new RaporGorevi(
                arac,
                kayitlar.hasarlar(),
                kayitlar.ekspertizler(),
                hedef
        );

        Thread raporThread = new Thread(
                gorev, "Rapor-Thread-" + aracId
        );

        System.out.println("Rapor hazırlanıyor...");

        raporThread.start();

        raporThreadBekle(raporThread);

        if (!gorev.isBasarili()) {

            throw new IOException(
                    "Rapor kaydedilemedi.",
                    gorev.getHata()
            );
        }

        System.out.println(
                "Rapor kaydedildi: "
                        + hedef.toAbsolutePath()
        );
    }

    // Rapor bitmeden konsolun devam etmesini önler.
    private void raporThreadBekle(Thread thread) {

        boolean kesildi = false;

        try {

            while (true) {

                try {
                    thread.join();
                    break;

                } catch (InterruptedException e) {
                    kesildi = true;
                }
            }

        } finally {

            if (kesildi) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Kaydedilmiş TXT raporunu okuyarak ekrana yazdırır.
    private void kayitliRaporAc() throws IOException {

        long aracId = giris.idOku("Araç ID: ");

        String metin = AnalizRaporu.raporOku(
                raporYolu(aracId)
        );

        System.out.println(metin);
    }

    // Platform bağımsız göreli rapor dosyası yolu oluşturur.
    private Path raporYolu(long aracId) {

        return Path.of(
                "reports" + File.separator
                        + "rapor-" + aracId + ".txt"
        );
    }
}
