package tr.bmt209;

import org.junit.jupiter.api.Test;

import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.service.EkspertizServisi;
import tr.bmt209.exception.KayitBulunamadiException;
import tr.bmt209.util.TarihAraci;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

class EkspertizTest {

    @Test
    void ekspertizEntegrasyonTesti()
            throws KayitBulunamadiException {

        KayitMerkezi merkez = KayitMerkezi.getInstance();
        EkspertizServisi servis = new EkspertizServisi();

        int baslangicSayisi = merkez.ekspertizSayisi();

        long aracId = 3001L;
        LocalDate bugun = LocalDate.now();

        Ekspertiz ekspertiz = new Ekspertiz(
                3011L, aracId, bugun,
                "Ahmet Yılmaz",
                "Sol kapı boyalı."
        );

        try {
            // Kayıtlı olmayan araca ekspertiz eklenmemeli.
            assertThrows(
                    KayitBulunamadiException.class,
                    () -> servis.ekspertizEkle(ekspertiz)
            );

            merkez.aracEkle(new SuvAraziAraci(
                    aracId, "BMW", "X5",
                    2022, 45000,
                    new BigDecimal("1000000"),
                    true, 21.5, 650.0, "Dizel"
            ));

            servis.ekspertizEkle(ekspertiz);

            assertEquals(
                    baslangicSayisi + 1,
                    merkez.ekspertizSayisi()
            );
            assertSame(ekspertiz, servis.ekspertizAra(3011L));

            // Aynı ID ile mevcut kaydı güncelle.
            Ekspertiz guncel = new Ekspertiz(
                    3011L, aracId, bugun,
                    "Ahmet Yılmaz",
                    "Sol kapı boyalı, kaput değişmiş."
            );

            servis.ekspertizGuncelle(guncel);

            assertEquals(
                    baslangicSayisi + 1,
                    merkez.ekspertizSayisi()
            );

            assertEquals(
                    "Sol kapı boyalı, kaput değişmiş.",
                    servis.ekspertizAra(3011L).getSonuc()
            );

            // Gelecekteki tarih kabul edilmemeli.
            assertThrows(
                    IllegalArgumentException.class,
                    () -> guncel.setTarih(bugun.plusDays(1))
            );

            assertEquals(bugun, guncel.getTarih());

            assertTrue(servis.ekspertizSil(3011L));
            assertEquals(
                    baslangicSayisi,
                    merkez.ekspertizSayisi()
            );

        } finally {
            merkez.ekspertizSil(3011L);
            merkez.aracSil(aracId);
        }
    }

    @Test
    void tarihIslemleriTesti() {

        LocalDate tarih = LocalDate.of(2026, 12, 26);

        assertEquals(
                "26.12.2026",
                TarihAraci.formatla(tarih)
        );

        assertEquals(
                tarih,
                TarihAraci.tariheCevir("26.12.2026")
        );

        assertThrows(
                DateTimeParseException.class,
                () -> TarihAraci.tariheCevir("31.02.2026")
        );

        assertEquals(
                tarih.plusDays(1),
                TarihAraci.gunEkle(tarih, 1)
        );

        assertEquals(
                tarih.minusDays(1),
                TarihAraci.gunCikar(tarih, 1)
        );

        assertTrue(
                TarihAraci.onceMi(tarih, tarih.plusDays(1))
        );
    }
}
