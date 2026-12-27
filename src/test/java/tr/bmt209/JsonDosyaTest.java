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
import tr.bmt209.model.IctenYanmaliOtomobil;
import tr.bmt209.model.ElektrikliOtomobil;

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


        // Dosyadaki kayıtları yeni nesneler olarak geri yükle.
        JsonDosya.Kayitlar okunan = json.oku();

        assertEquals(1, okunan.araclar().size());
        assertEquals(1, okunan.hasarlar().size());
        assertEquals(1, okunan.ekspertizler().size());

        Arac okunanArac = okunan.araclar().get(0);
        Hasar okunanHasar = okunan.hasarlar().get(0);
        Ekspertiz okunanEkspertiz = okunan.ekspertizler().get(0);

        // Araç bilgileri korunmalı.
        assertInstanceOf(SuvAraziAraci.class, okunanArac);
        assertNotSame(arac, okunanArac);
        assertEquals(1L, okunanArac.getAracId());
        assertEquals("BMW", okunanArac.getMarka());

        // Hasar türü ve maliyeti korunmalı.
        assertInstanceOf(BoyaHasari.class, okunanHasar);
        assertNotSame(hasar, okunanHasar);
        assertEquals(101L, okunanHasar.getKayitId());
        assertEquals(tarih, okunanHasar.getTarih());
        assertEquals(ParcaDurumu.BOYALI, okunanHasar.getDurum());
        assertTrue(okunanHasar.isOdendi());

        assertEquals(
                0,
                new BigDecimal("2500").compareTo(
                        okunanHasar.toplamMaliyet()
                )
        );

        // Ekspertiz bilgileri korunmalı.
        assertEquals(301L, okunanEkspertiz.getKayitId());
        assertEquals(tarih, okunanEkspertiz.getTarih());
        assertEquals("Kaput boyalı.", okunanEkspertiz.getSonuc());

    }

    @Test
    void eksikDosyaTesti() throws IOException {

        Path yol = klasor.resolve("olmayan.json");
        JsonDosya json = new JsonDosya(yol);

        JsonDosya.Kayitlar kayitlar = json.oku();

        assertTrue(kayitlar.araclar().isEmpty());
        assertTrue(kayitlar.hasarlar().isEmpty());
        assertTrue(kayitlar.ekspertizler().isEmpty());

        assertFalse(Files.exists(yol));
    }

    @Test
    void bozukDosyaTesti() throws IOException {

        Path yol = klasor.resolve("bozuk.json");

        String bozukIcerik = "{ gecersiz json";

        Files.writeString(yol, bozukIcerik);

        JsonDosya json = new JsonDosya(yol);

        assertThrows(IOException.class, json::oku);

        assertThrows(
                IOException.class,
                () -> json.kaydet(
                        List.of(), List.of(), List.of()
                )
        );

        // Bozuk dosyanın üzerine yazılmamalı.
        assertEquals(bozukIcerik, Files.readString(yol));
    }

    @Test
    void veriButunluguTesti() throws IOException {

        Path yol = klasor.resolve("kayitlar.json");
        JsonDosya json = new JsonDosya(yol);

        Arac arac = new SuvAraziAraci(
                1L, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );

        Ekspertiz ekspertiz = new Ekspertiz(
                301L, 999L, LocalDate.now(),
                "Ahmet Yılmaz", "Kontrol edildi."
        );

        // Önce geçerli bir dosya oluştur.
        json.kaydet(
                List.of(arac), List.of(), List.of()
        );

        String eskiIcerik = Files.readString(yol);

        // Aynı araç ID'si iki defa kaydedilmemeli.
        assertThrows(
                IOException.class,
                () -> json.kaydet(
                        List.of(arac, arac),
                        List.of(),
                        List.of()
                )
        );

        // Sistemde bulunmayan araca ekspertiz eklenmemeli.
        assertThrows(
                IOException.class,
                () -> json.kaydet(
                        List.of(arac),
                        List.of(),
                        List.of(ekspertiz)
                )
        );

        assertEquals(eskiIcerik, Files.readString(yol));
    }

    // JSON üzerinden geri yüklenen nesnelerin alt sınıf türlerini koruduğunu doğrular.
    @Test
    void tumAltTurleriGeriYuklemeTesti() throws IOException {

        Path yol = klasor.resolve("tum-kayitlar.json");
        JsonDosya json = new JsonDosya(yol);

        LocalDate tarih = LocalDate.now();

        // Araçlar
        Arac suv = new SuvAraziAraci(
                1L, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );

        Arac benzinli = new IctenYanmaliOtomobil(
                2L, "Audi", "RS6",
                2023, 35000,
                new BigDecimal("2000000"),
                5, 5, "Station Wagon", true,
                3996, 600, 12.5, 73, "Benzin"
        );

        Arac elektrikli = new ElektrikliOtomobil(
                3L, "Porsche", "Taycan",
                2024, 20000,
                new BigDecimal("3000000"),
                4, 4, "Sedan", true,
                83.7, 97, 18.3, true
        );

        // Hasarlar
        Hasar boya = new BoyaHasari(
                101L, 1L, "Kaput",
                ParcaDurumu.BOYALI, tarih.minusDays(30),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        boya.setOdendi(true);

        Hasar degisim = new ParcaDegisimi(
                102L, 1L, "Sol kapı",
                ParcaDurumu.DEGISEN, tarih,
                new BigDecimal("1000"),
                new BigDecimal("4"),
                new BigDecimal("500"),
                new BigDecimal("8000")
        );

        Hasar mekanik = new MekanikHasar(
                103L, 2L, "Fren sistemi",
                ParcaDurumu.HASARLI, tarih,
                new BigDecimal("6000"),
                new BigDecimal("500"),
                new BigDecimal("5"),
                new BigDecimal("600")
        );

        Hasar yapisal = new YapisalHasar(
                104L, 3L, "Şasi",
                ParcaDurumu.HASARLI, tarih,
                new BigDecimal("12000"),
                new BigDecimal("1500"),
                new BigDecimal("8"),
                new BigDecimal("750"),
                true
        );

        Ekspertiz ekspertiz = new Ekspertiz(
                301L, 1L, tarih,
                "Ahmet Yılmaz",
                "Kaput boyalı, sol kapı değişmiş."
        );

        json.kaydet(
                List.of(suv, benzinli, elektrikli),
                List.of(boya, degisim, mekanik, yapisal),
                List.of(ekspertiz)
        );

        JsonObject ilkJson = JsonParser.parseString(
                Files.readString(yol)
        ).getAsJsonObject();

        // Yeni bir JsonDosya nesnesiyle kayıtları oku.
        JsonDosya.Kayitlar okunan = new JsonDosya(yol).oku();

        assertEquals(3, okunan.araclar().size());
        assertEquals(4, okunan.hasarlar().size());
        assertEquals(1, okunan.ekspertizler().size());

        // Araç türleri
        assertInstanceOf(
                SuvAraziAraci.class, okunan.araclar().get(0)
        );

        assertInstanceOf(
                IctenYanmaliOtomobil.class, okunan.araclar().get(1)
        );

        assertInstanceOf(
                ElektrikliOtomobil.class, okunan.araclar().get(2)
        );

        // Hasar türleri
        assertInstanceOf(
                BoyaHasari.class, okunan.hasarlar().get(0)
        );

        assertInstanceOf(
                ParcaDegisimi.class, okunan.hasarlar().get(1)
        );

        assertInstanceOf(
                MekanikHasar.class, okunan.hasarlar().get(2)
        );

        YapisalHasar okunanYapisal = assertInstanceOf(
                YapisalHasar.class, okunan.hasarlar().get(3)
        );

        assertTrue(okunanYapisal.isSasiHasari());

        assertTrue(okunan.hasarlar().get(0).isOdendi());
        assertFalse(okunan.hasarlar().get(1).isOdendi());

        // Maliyetler değişmemeli.
        List<Hasar> eskiHasarlar = List.of(
                boya, degisim, mekanik, yapisal
        );

        for (int i = 0; i < eskiHasarlar.size(); i++) {
            assertEquals(
                    0,
                    eskiHasarlar.get(i).toplamMaliyet()
                            .compareTo(
                                    okunan.hasarlar().get(i)
                                            .toplamMaliyet()
                            )
            );
        }

        // Geri yüklenen kayıtları tekrar kaydet.
        json.kaydet(
                okunan.araclar(),
                okunan.hasarlar(),
                okunan.ekspertizler()
        );

        JsonObject sonJson = JsonParser.parseString(
                Files.readString(yol)
        ).getAsJsonObject();

        // JSON içeriği değişmemeli.
        assertEquals(ilkJson, sonJson);
    }


}
