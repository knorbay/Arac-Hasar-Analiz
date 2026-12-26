package tr.bmt209;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tr.bmt209.io.RaporGorevi;
import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.model.hasar.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RaporGoreviTest {

    @TempDir
    Path klasor;

    private Arac ornekArac() {
        return new SuvAraziAraci(
                1L, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );
    }

    @Test
    void raporThreadTesti()
            throws IOException, InterruptedException {

        Hasar hasar = new ParcaDegisimi(
                101L, 1L, "Sol kapı",
                ParcaDurumu.DEGISEN,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("4"),
                new BigDecimal("500"),
                new BigDecimal("8000")
        );

        Path hedef = klasor.resolve("rapor-1.txt");

        RaporGorevi gorev = new RaporGorevi(
                ornekArac(),
                List.of(hasar),
                List.of(),
                hedef
        );

        Thread thread = new Thread(
                gorev, "Rapor-Thread"
        );

        assertFalse(gorev.isTamamlandi());

        thread.start();
        thread.join(5000);

        assertFalse(thread.isAlive());
        assertTrue(gorev.isTamamlandi());
        assertTrue(gorev.isBasarili());
        assertNull(gorev.getHata());

        assertTrue(Files.exists(hedef));

        String rapor = Files.readString(hedef);

        assertTrue(rapor.contains("BMW X5"));
        assertTrue(rapor.contains("Sol kapı"));
        assertTrue(rapor.contains(
                "Güncel onarım maliyeti: 11000 TL"
        ));
    }

    @Test
    void raporThreadHataTesti()
            throws IOException, InterruptedException {

        // Klasör yerine dosya kullanarak yazma hatası oluştur.
        Path dosya = klasor.resolve("engel.txt");
        Files.writeString(dosya, "Test");

        Path hedef = dosya.resolve("rapor.txt");

        RaporGorevi gorev = new RaporGorevi(
                ornekArac(),
                List.of(),
                List.of(),
                hedef
        );

        Thread thread = new Thread(gorev);

        thread.start();
        thread.join(5000);

        assertFalse(thread.isAlive());
        assertTrue(gorev.isTamamlandi());
        assertFalse(gorev.isBasarili());
        assertInstanceOf(
                IOException.class, gorev.getHata()
        );
    }
}
