package tr.bmt209;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import tr.bmt209.io.JsonDosya;
import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.hasar.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonDosyaTest {

    @TempDir
    Path klasor;

    @Test
    void jsonKaydetmeTesti() throws IOException {

        Path yol = klasor.resolve("kayitlar.json");
        JsonDosya json = new JsonDosya(yol);

        LocalDate tarih = LocalDate.now();

        Arac arac = new SuvAraziAraci(
                1L, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );

        Hasar hasar = new BoyaHasari(
                101L, 1L, "Kaput",
                ParcaDurumu.BOYALI, tarih,
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        hasar.setOdendi(true);

        Ekspertiz ekspertiz = new Ekspertiz(
                301L, 1L, tarih,
                "Ahmet Yılmaz", "Kaput boyalı."
        );

        json.kaydet(
                List.of(arac),
                List.of(hasar),
                List.of(ekspertiz)
        );

        assertTrue(Files.exists(yol));

        JsonObject kok = JsonParser.parseString(
                Files.readString(yol)
        ).getAsJsonObject();

        assertEquals(1, kok.getAsJsonArray("araclar").size());
        assertEquals(1, kok.getAsJsonArray("hasarlar").size());
        assertEquals(1, kok.getAsJsonArray("ekspertizler").size());

        JsonObject hasarJson = kok.getAsJsonArray("hasarlar")
                .get(0).getAsJsonObject();

        assertEquals(
                "BoyaHasari",
                hasarJson.get("altTur").getAsString()
        );

        assertEquals(
                tarih.toString(),
                hasarJson.get("tarih").getAsString()
        );

        assertTrue(hasarJson.get("odendi").getAsBoolean());

        assertEquals(
                0,
                new BigDecimal("2500").compareTo(
                        hasarJson.get("toplamMaliyet")
                                .getAsBigDecimal()
                )
        );
    }
}
