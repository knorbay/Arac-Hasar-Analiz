package tr.bmt209;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tr.bmt209.io.JsonDosya;
import tr.bmt209.io.KayitYukleyici;
import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.hasar.*;
import tr.bmt209.repository.KayitMerkezi;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Files;
import java.time.LocalDate;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KayitYukleyiciTest {

    @TempDir
    Path klasor;

    @Test
    void kayitlariMerkezeYuklemeTesti() throws Exception {

        KayitMerkezi merkez = KayitMerkezi.getInstance();

        JsonDosya json = new JsonDosya(
                klasor.resolve("kayitlar.json")
        );

        LocalDate tarih = LocalDate.now();

        Arac arac = new SuvAraziAraci(
                910001L, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );

        Hasar hasar = new BoyaHasari(
                910101L, 910001L, "Kaput",
                ParcaDurumu.BOYALI, tarih,
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        hasar.setOdendi(true);

        Ekspertiz ekspertiz = new Ekspertiz(
                910301L, 910001L, tarih,
                "Ahmet Yılmaz", "Kaput boyalı."
        );

        json.kaydet(
                List.of(arac),
                List.of(hasar),
                List.of(ekspertiz)
        );

        try {
            KayitYukleyici.yukle(json);

            assertNotNull(merkez.aracAra(910001L));
            assertNotNull(merkez.hasarAra(910101L));
            assertNotNull(merkez.ekspertizAra(910301L));

            assertEquals(
                    "BMW",
                    merkez.aracAra(910001L).getMarka()
            );

            assertTrue(
                    merkez.hasarAra(910101L).isOdendi()
            );

            assertEquals(
                    "Kaput boyalı.",
                    merkez.ekspertizAra(910301L).getSonuc()
            );

            assertNotSame(
                    arac, merkez.aracAra(910001L)
            );

        } finally {

            // Diğer testleri etkilememesi için kayıtları kaldır.
            merkez.ekspertizSil(910301L);
            merkez.hasarSil(910101L);
            merkez.aracSil(910001L);
        }
    }

    // Bozuk JSON yüklenmeye çalışıldığında mevcut kayıtların korunmasını doğrular.
    @Test
    void bozukDosyaYuklemeTesti() throws IOException {

        Path yol = klasor.resolve("bozuk.json");

        String icerik = "{ gecersiz json";

        Files.writeString(yol, icerik);

        JsonDosya json = new JsonDosya(yol);

        KayitMerkezi merkez = KayitMerkezi.getInstance();

        int aracSayisi = merkez.aracSayisi();
        int hasarSayisi = merkez.hasarSayisi();
        int ekspertizSayisi = merkez.ekspertizSayisi();

        assertThrows(
                IOException.class,
                () -> KayitYukleyici.yukle(json)
        );

        assertEquals(aracSayisi, merkez.aracSayisi());
        assertEquals(hasarSayisi, merkez.hasarSayisi());
        assertEquals(ekspertizSayisi, merkez.ekspertizSayisi());

        assertEquals(icerik, Files.readString(yol));
    }
}
