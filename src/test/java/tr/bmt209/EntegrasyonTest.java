package tr.bmt209;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;

import tr.bmt209.io.JsonDosya;
import tr.bmt209.io.OtomatikKayitThread;
import tr.bmt209.io.RaporGorevi;
import tr.bmt209.model.Arac;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.model.hasar.*;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.service.AnalizRaporu;
import tr.bmt209.util.TarihAraci;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class EntegrasyonTest {

    @TempDir
    Path klasor;

    private final KayitMerkezi merkez =
            KayitMerkezi.getInstance();

    private static final long ARAC_ID = 920001L;
    private static final long HASAR_ID = 920101L;
    private static final long EKSPERTIZ_ID = 920301L;

    @BeforeEach
    void hazirla() throws Exception {

        Arac arac = new SuvAraziAraci(
                ARAC_ID, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );

        Hasar hasar = new BoyaHasari(
                HASAR_ID, ARAC_ID, "Kaput",
                ParcaDurumu.BOYALI,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        Ekspertiz ekspertiz = new Ekspertiz(
                EKSPERTIZ_ID, ARAC_ID,
                LocalDate.now(),
                "Ahmet Yılmaz",
                "Kaput boyalı."
        );

        merkez.aracEkle(arac);
        merkez.hasarEkle(hasar);
        merkez.ekspertizEkle(ekspertiz);
    }

    @AfterEach
    void temizle() {

        merkez.ekspertizSil(EKSPERTIZ_ID);
        merkez.hasarSil(HASAR_ID);
        merkez.aracSil(ARAC_ID);
    }

    // Anlık görüntüde yapılan değişikliklerin merkezi depoyu etkilemediğini doğrular.
    @Test
    void derinKopyaTesti() {

        JsonDosya.Kayitlar kopya =
                merkez.anlikGoruntuAl();

        Arac kopyaArac = kopya.araclar().stream()
                .filter(a -> a.getAracId() == ARAC_ID)
                .findFirst().orElseThrow();

        Hasar kopyaHasar = kopya.hasarlar().stream()
                .filter(h -> h.getKayitId() == HASAR_ID)
                .findFirst().orElseThrow();

        Ekspertiz kopyaEkspertiz =
                kopya.ekspertizler().stream()
                        .filter(e -> e.getKayitId() == EKSPERTIZ_ID)
                        .findFirst().orElseThrow();

        assertNotSame(
                merkez.aracAra(ARAC_ID), kopyaArac
        );

        assertNotSame(
                merkez.hasarAra(HASAR_ID), kopyaHasar
        );

        assertNotSame(
                merkez.ekspertizAra(EKSPERTIZ_ID),
                kopyaEkspertiz
        );

        assertInstanceOf(SuvAraziAraci.class, kopyaArac);
        assertInstanceOf(BoyaHasari.class, kopyaHasar);

        assertFalse(kopyaHasar.isOdendi());

        // Kopyadaki değişiklik asıl kaydı etkilememeli.
        kopyaHasar.setOdendi(true);

        assertFalse(
                merkez.hasarAra(HASAR_ID).isOdendi()
        );

        assertTrue(kopyaHasar.isOdendi());
    }

    @Test
    void bagliKaydiOlanAracSilinemezTesti()
            throws Exception {

        assertFalse(merkez.aracSil(ARAC_ID));
        assertTrue(merkez.aracVarMi(ARAC_ID));

        Ekspertiz ekspertiz =
                merkez.ekspertizAra(EKSPERTIZ_ID);

        // Sadece hasar kaydı varken silmeyi dene.
        merkez.ekspertizSil(EKSPERTIZ_ID);

        assertFalse(merkez.aracSil(ARAC_ID));

        // Sadece ekspertiz kaydı varken silmeyi dene.
        merkez.ekspertizEkle(ekspertiz);
        merkez.hasarSil(HASAR_ID);

        assertFalse(merkez.aracSil(ARAC_ID));

        // Bağlı kayıt kalmadığında araç silinebilir.
        merkez.ekspertizSil(EKSPERTIZ_ID);

        assertTrue(merkez.aracSil(ARAC_ID));
        assertFalse(merkez.aracVarMi(ARAC_ID));
    }

    @Test
    void otomatikKayitVeThreadKapanisTesti()
            throws Exception {

        JsonDosya json = new JsonDosya(
                klasor.resolve("kayitlar.json")
        );

        OtomatikKayitThread thread =
                new OtomatikKayitThread(json);

        thread.start();

        try {
            assertTrue(thread.isAlive());

        } finally {
            thread.durdur();
            thread.join(5000);
        }

        assertFalse(thread.isAlive());

        // Kapanışta son kayıt alınır.
        thread.kaydet();

        JsonDosya.Kayitlar okunan = json.oku();

        assertTrue(okunan.araclar().stream()
                .anyMatch(a -> a.getAracId() == ARAC_ID));

        assertTrue(okunan.hasarlar().stream()
                .anyMatch(h -> h.getKayitId() == HASAR_ID));

        assertTrue(okunan.ekspertizler().stream()
                .anyMatch(e -> e.getKayitId() == EKSPERTIZ_ID));
    }

    @Test
    void kayitHatasiVeTekrarDenemeTesti()
            throws Exception {

        Path engel = klasor.resolve("engel");

        // Klasör olması gereken yerde dosya oluştur.
        Files.writeString(engel, "Test");

        JsonDosya json = new JsonDosya(
                engel.resolve("kayitlar.json")
        );

        OtomatikKayitThread kayit =
                new OtomatikKayitThread(json);

        assertThrows(IOException.class, kayit::kaydet);

        assertEquals("Test", Files.readString(engel));

        // Dosya yazmayı engelleyen durumu kaldır.
        Files.delete(engel);

        assertDoesNotThrow(kayit::kaydet);

        assertTrue(Files.exists(
                engel.resolve("kayitlar.json")
        ));

        assertTrue(json.oku().araclar().stream()
                .anyMatch(a -> a.getAracId() == ARAC_ID));
    }

    // Eş zamanlı JSON kaydı ve rapor üretiminde veri tutarlılığını kontrol eder.
    @Test
    void esZamanliKayitVeRaporTesti()
            throws Exception {

        Path jsonYolu = klasor.resolve("kayitlar.json");
        Path raporYolu = klasor.resolve("rapor.txt");

        JsonDosya json = new JsonDosya(jsonYolu);

        OtomatikKayitThread otomatikKayit =
                new OtomatikKayitThread(json);

        JsonDosya.Kayitlar kopya =
                merkez.anlikGoruntuAl();

        Arac arac = kopya.araclar().stream()
                .filter(a -> a.getAracId() == ARAC_ID)
                .findFirst().orElseThrow();

        RaporGorevi raporGorevi = new RaporGorevi(
                arac,
                kopya.hasarlar(),
                kopya.ekspertizler(),
                raporYolu
        );

        ExecutorService executor =
                Executors.newFixedThreadPool(
                        2, Thread.ofPlatform().daemon().factory()
                );

        CountDownLatch basla = new CountDownLatch(1);

        try {
            Future<Void> kayitSonucu =
                    executor.submit(() -> {

                        basla.await();
                        otomatikKayit.kaydet();
                        return null;
                    });

            Future<Void> raporSonucu =
                    executor.submit(() -> {

                        basla.await();
                        raporGorevi.run();
                        return null;
                    });

            // İki görevin de başlamasına izin ver.
            basla.countDown();

            kayitSonucu.get(5, TimeUnit.SECONDS);
            raporSonucu.get(5, TimeUnit.SECONDS);

            assertTrue(raporGorevi.isBasarili());

            assertTrue(Files.exists(jsonYolu));
            assertTrue(Files.exists(raporYolu));

            String rapor = Files.readString(raporYolu);

            assertTrue(rapor.contains("BMW X5"));
            assertTrue(rapor.contains("Kaput"));

            assertTrue(rapor.contains(
                    "Güncel onarım maliyeti: 2500 TL"
            ));

            assertTrue(json.oku().hasarlar().stream()
                    .anyMatch(h -> h.getKayitId() == HASAR_ID));

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void raporKaydetOverloadingTesti() throws Exception {

        JsonDosya.Kayitlar kopya =
                merkez.anlikGoruntuAl();

        Arac arac = kopya.araclar().stream()
                .filter(a -> a.getAracId() == ARAC_ID)
                .findFirst()
                .orElseThrow();

        AnalizRaporu rapor = new AnalizRaporu(
                arac,
                kopya.hasarlar(),
                kopya.ekspertizler()
        );

        Path varsayilan = klasor.resolve("varsayilan.txt");
        Path ozet = klasor.resolve("ozet.txt");
        Path detay = klasor.resolve("detay.txt");

        rapor.kaydet(varsayilan);
        rapor.kaydet(ozet, false);
        rapor.kaydet(detay, true);

        assertEquals(
                rapor.raporOlustur(),
                Files.readString(varsayilan)
        );

        assertEquals(
                rapor.raporOlustur(false),
                Files.readString(ozet)
        );

        assertEquals(
                rapor.raporOlustur(true),
                Files.readString(detay)
        );
    }

    @Test
    void raporOkuOverloadingTesti() throws Exception {

        Path yol = klasor.resolve("rapor.txt");

        String icerik = "Araç hasar raporu\n"
                + "Güncel maliyet: 2500 TL\n";

        Files.writeString(yol, icerik);

        assertEquals(
                icerik,
                AnalizRaporu.raporOku(yol)
        );

        assertEquals(
                icerik,
                AnalizRaporu.raporOku(yol.toFile())
        );
    }

    @Test
    void sonOtuzGunTarihAraligiTesti() {

        LocalDate bugun = LocalDate.of(2026, 12, 27);

        assertFalse(TarihAraci.sonOtuzGunIcindeMi(
                LocalDate.of(2026, 11, 27), bugun
        ));

        assertTrue(TarihAraci.sonOtuzGunIcindeMi(
                LocalDate.of(2026, 11, 28), bugun
        ));

        assertTrue(TarihAraci.sonOtuzGunIcindeMi(
                LocalDate.of(2026, 12, 15), bugun
        ));

        assertTrue(TarihAraci.sonOtuzGunIcindeMi(
                bugun, bugun
        ));

        assertFalse(TarihAraci.sonOtuzGunIcindeMi(
                LocalDate.of(2026, 12, 28), bugun
        ));
    }

    @Test
    void rapordaSonOtuzGunHasarSayisiTesti() {

        JsonDosya.Kayitlar kopya =
                merkez.anlikGoruntuAl();

        Arac arac = kopya.araclar().stream()
                .filter(a -> a.getAracId() == ARAC_ID)
                .findFirst()
                .orElseThrow();

        AnalizRaporu rapor = new AnalizRaporu(
                arac,
                kopya.hasarlar(),
                kopya.ekspertizler()
        );

        assertTrue(rapor.ozet().contains(
                "Son 30 takvim günündeki hasar sayısı: 1"
        ));
    }

}
