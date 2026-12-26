package tr.bmt209;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.hasar.*;
import tr.bmt209.service.AnalizRaporu;
import tr.bmt209.service.Raporlanabilir;
import tr.bmt209.service.MaliyetHesaplanabilir;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalizRaporuTest {

    @TempDir
    Path klasor;

    @Test
    void raporOlusturmaVeOkumaTesti() throws IOException {

        LocalDate tarih = LocalDate.now();

        Arac arac = new SuvAraziAraci(
                1L, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );

        Hasar eski = new BoyaHasari(
                101L, 1L, "Kaput",
                ParcaDurumu.BOYALI,
                tarih.minusDays(30),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        eski.setOdendi(true);

        Hasar guncel = new ParcaDegisimi(
                102L, 1L, "Sol kapı",
                ParcaDurumu.DEGISEN, tarih,
                new BigDecimal("1000"),
                new BigDecimal("4"),
                new BigDecimal("500"),
                new BigDecimal("8000")
        );

        Ekspertiz ekspertiz = new Ekspertiz(
                301L, 1L, tarih,
                "Ahmet Yılmaz",
                "Sol kapı değişmiş, kaput boyalı."
        );

        AnalizRaporu rapor = new AnalizRaporu(
                arac,
                List.of(eski, guncel),
                List.of(ekspertiz)
        );

        // Aynı nesneyi iki farklı interface üzerinden kullan.
        MaliyetHesaplanabilir maliyet = rapor;
        Raporlanabilir raporlanabilir = rapor;

        assertEquals(
                0,
                new BigDecimal("9000")
                        .compareTo(maliyet.parcaTutari())
        );

        assertEquals(
                0,
                new BigDecimal("2000")
                        .compareTo(maliyet.iscilikTutari())
        );

        assertEquals(
                0,
                new BigDecimal("11000")
                        .compareTo(maliyet.toplamMaliyet())
        );

        String metin = raporlanabilir.raporOlustur();

        assertTrue(metin.contains("BMW X5"));
        assertTrue(metin.contains("HASAR GEÇMİŞİ"));
        assertTrue(metin.contains("EKSPERTİZ KAYITLARI"));
        assertTrue(metin.contains("Ödendi"));
        assertTrue(metin.contains("Ödenmedi"));
        assertTrue(metin.contains("2500 TL"));
        assertTrue(metin.contains("55000.00 TL"));
        assertTrue(metin.contains("945000.00 TL"));
        assertTrue(metin.contains(ekspertiz.getSonuc()));

        // Özet ve detaylı raporu kontrol et.
        assertEquals(rapor.ozet(),
                rapor.raporOlustur(false));

        assertEquals(metin,
                rapor.raporOlustur(true));

        // Raporu kaydet ve tekrar oku.
        Path hedef = klasor.resolve("rapor-1.txt");

        raporlanabilir.kaydet(hedef);

        assertTrue(Files.exists(hedef));

        String okunan = AnalizRaporu.raporOku(hedef);

        assertEquals(metin, okunan);
    }

    @Test
    void olmayanRaporTesti() {

        Path hedef = klasor.resolve("olmayan.txt");

        assertThrows(
                IOException.class,
                () -> AnalizRaporu.raporOku(hedef)
        );
    }
}
