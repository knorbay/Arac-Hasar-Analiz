package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tr.bmt209.exception.GecersizHasarException;

//Hasar sınıfının temel maliyet ve veri doğrulama işlemlerini test eder.
class HasarTest {

    //Testler için örnek bir hasar nesnesi
    private Hasar ornek() {

        return new Hasar(
                101,
                1,
                "Sol kapı",
                ParcaDurumu.HASARLI
        ) {

            //Örnek hasarın işlem türünü döndürür.
            @Override
            public HasarTuru tur() {
                return HasarTuru.DEGISIM;
            }

            @Override
            public String riskNotu() {
                return "";
            }

            @Override
            public BigDecimal parcaTutari() {
                return new BigDecimal("9000");
            }

            @Override
            public BigDecimal iscilikTutari() {
                return new BigDecimal("2000");
            }
        };
    }

    //Toplam onarım maliyetinin doğruluğunu sınar.
    @Test
    void toplamDogru() {
        assertEquals(
                0,
                new BigDecimal("11000")
                        .compareTo(ornek().toplamMaliyet())
        );
    }

    //Gelecekteki bir tarihin reddedildiğini sınar.
    @Test
    void ileriTarihReddedilir() {

        Hasar h = ornek();

        assertThrows(
                IllegalArgumentException.class,
                () -> h.setTarih(
                        LocalDate.now().plusDays(1)
                )
        );
    }

    //Boş parça adını reddeder ve eski adı korur.
    @Test
    void bosParcaAdiReddedilir() {

        Hasar h = ornek();

        String eskiParca = h.getParca();

        assertThrows(
                IllegalArgumentException.class,
                () -> h.setParca("   ")
        );

        assertEquals(eskiParca, h.getParca());
    }


    // Boya hasarının toplam maliyetini ve türünü sınar.
    @Test
    void boyaHasariMaliyetiDogru() {

        Hasar hasar = new BoyaHasari(
                102,
                1,
                "Sol kapı",
                ParcaDurumu.HASARLI,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        assertEquals(HasarTuru.BOYA, hasar.tur());

        assertEquals(
                0,
                new BigDecimal("1500")
                        .compareTo(hasar.iscilikTutari())
        );

        assertEquals(
                0,
                new BigDecimal("2500")
                        .compareTo(hasar.toplamMaliyet())
        );
    }


    // Parça değişimi maliyetinin doğruluğunu sınar.
    @Test
    void parcaDegisimiMaliyetiDogru() {

        Hasar hasar = new ParcaDegisimi(
                103,
                1,
                "Ön tampon",
                ParcaDurumu.HASARLI,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("4"),
                new BigDecimal("500"),
                new BigDecimal("8000")
        );

        assertEquals(HasarTuru.DEGISIM, hasar.tur());

        assertEquals(
                0,
                new BigDecimal("9000")
                        .compareTo(hasar.parcaTutari())
        );

        assertEquals(
                0,
                new BigDecimal("2000")
                        .compareTo(hasar.iscilikTutari())
        );

        assertEquals(
                0,
                new BigDecimal("11000")
                        .compareTo(hasar.toplamMaliyet())
        );
    }


    // Mekanik hasarın maliyet hesabını ve türünü sınar.
    @Test
    void mekanikHasarMaliyetiDogru() {

        Hasar hasar = new MekanikHasar(
                104,
                1,
                "Fren sistemi",
                ParcaDurumu.HASARLI,
                LocalDate.now(),
                new BigDecimal("6000"),
                new BigDecimal("500"),
                new BigDecimal("5"),
                new BigDecimal("600")
        );

        assertEquals(HasarTuru.MEKANIK, hasar.tur());

        assertEquals(
                0,
                new BigDecimal("6500")
                        .compareTo(hasar.parcaTutari())
        );

        assertEquals(
                0,
                new BigDecimal("3000")
                        .compareTo(hasar.iscilikTutari())
        );

        assertEquals(
                0,
                new BigDecimal("9500")
                        .compareTo(hasar.toplamMaliyet())
        );
    }


    // Yapısal hasarın maliyetini ve risk notunu sınar.
    @Test
    void yapisalHasarMaliyetiVeRiskiDogru() {

        YapisalHasar hasar = new YapisalHasar(
                105,
                1,
                "Şasi",
                ParcaDurumu.HASARLI,
                LocalDate.now(),
                new BigDecimal("12000"),
                new BigDecimal("1500"),
                new BigDecimal("8"),
                new BigDecimal("750"),
                true
        );

        assertEquals(HasarTuru.YAPISAL, hasar.tur());

        assertEquals(
                0,
                new BigDecimal("12000")
                        .compareTo(hasar.parcaTutari())
        );

        assertEquals(
                0,
                new BigDecimal("7500")
                        .compareTo(hasar.iscilikTutari())
        );

        assertEquals(
                0,
                new BigDecimal("19500")
                        .compareTo(hasar.toplamMaliyet())
        );

        assertTrue(hasar.isSasiHasari());

        assertEquals(
                "Yüksek risk: Şasi hasarı mevcut.",
                hasar.riskNotu()
        );

        hasar.setSasiHasari(false);

        assertEquals(
                "Yapısal hasar: Uzman kontrolü gerekli.",
                hasar.riskNotu()
        );
    }


    // Geçersiz işçilik süresini reddeder ve eski değeri korur.
    @Test
    void gecersizIscilikSaatiReddedilir() {

        BoyaHasari hasar = new BoyaHasari(
                106,
                1,
                "Sol kapı",
                ParcaDurumu.HASARLI,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        assertThrows(
                GecersizHasarException.class,
                () -> hasar.setIscilikSaati(
                        new BigDecimal("-1")
                )
        );

        assertThrows(
                GecersizHasarException.class,
                () -> hasar.setIscilikSaati(null)
        );

        assertEquals(
                new BigDecimal("3"),
                hasar.getIscilikSaati()
        );
    }

    // Geçersiz saatlik ücreti reddeder ve eski değeri korur.
    @Test
    void gecersizSaatlikUcretReddedilir() {

        BoyaHasari hasar = new BoyaHasari(
                107,
                1,
                "Ön kaput",
                ParcaDurumu.HASARLI,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        assertThrows(
                GecersizHasarException.class,
                () -> hasar.setSaatlikIscilikUcreti(
                        new BigDecimal("-500")
                )
        );

        assertThrows(
                GecersizHasarException.class,
                () -> hasar.setSaatlikIscilikUcreti(null)
        );

        assertEquals(
                new BigDecimal("500"),
                hasar.getSaatlikIscilikUcreti()
        );
    }


}
