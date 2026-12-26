package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tr.bmt209.exception.GecersizHasarException;
import tr.bmt209.repository.KayitDeposu;
import tr.bmt209.service.HasarServisi;
import java.util.List;
import java.util.Map;
import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.exception.KayitBulunamadiException;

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


    @Test
    void odemeDurumuTesti() {
        Hasar hasar = ornek();

        assertFalse(hasar.isOdendi());

        hasar.setOdendi(true);

        assertTrue(hasar.isOdendi());

        // Ödeme durumu hasarın gerçek maliyetini değiştirmemeli.
        assertEquals(
                0,
                new BigDecimal("11000").compareTo(hasar.toplamMaliyet())
        );
    }


    @Test
    void hasarDeposuTesti() {
        KayitDeposu<Hasar> depo = new KayitDeposu<>();
        Hasar hasar = ornek();

        // Hasarı depoya ekliyoruz.
        depo.ekle(hasar.getKayitId(), hasar);

        assertEquals(1, depo.kayitSayisi());
        assertSame(hasar, depo.ara(hasar.getKayitId()));

        // Aynı ID ile ikinci kayıt eklenmemeli.
        assertThrows(
                IllegalArgumentException.class,
                () -> depo.ekle(hasar.getKayitId(), hasar)
        );

        // Hasarı siliyoruz.
        assertTrue(depo.sil(hasar.getKayitId()));
        assertTrue(depo.bosMu());
    }


    @Test
    void hasarGecmisiGruplamaTesti() {
        HasarServisi servis = new HasarServisi();

        Hasar eskiHasar = ornek();
        eskiHasar.setTarih(LocalDate.now().minusDays(30));
        eskiHasar.setOdendi(true);

        Hasar yeniHasar = new BoyaHasari(
                108L,
                1L,
                "Sağ kapı",
                ParcaDurumu.BOYALI,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        Hasar digerHasar = new BoyaHasari(
                109L,
                2L,
                "Kaput",
                ParcaDurumu.BOYALI,
                LocalDate.now(),
                new BigDecimal("1500"),
                new BigDecimal("2"),
                new BigDecimal("500")
        );

        Map<Long, List<Hasar>> gecmis = servis.gecmisiGrupla(
                List.of(eskiHasar, yeniHasar, digerHasar)
        );

        // İki farklı araç olmalı.
        assertEquals(2, gecmis.size());

        // İlk aracın iki hasarı olmalı.
        assertEquals(2, gecmis.get(1L).size());

        // Yeni hasar ilk sırada olmalı.
        assertSame(yeniHasar, gecmis.get(1L).get(0));

        // Ödenmiş hasar geçmişte kalmalı.
        assertSame(eskiHasar, gecmis.get(1L).get(1));

        // Diğer aracın hasarı ayrı tutulmalı.
        assertEquals(1, gecmis.get(2L).size());
        assertSame(digerHasar, gecmis.get(2L).get(0));
    }


    @Test
    void hasarServisiEntegrasyonTesti()
            throws KayitBulunamadiException {

        KayitMerkezi merkez = KayitMerkezi.getInstance();
        HasarServisi servis = new HasarServisi();

        long aracId = 2001L;

        Arac arac = new SuvAraziAraci(
                aracId, "BMW", "X5",
                2022, 45000,
                new BigDecimal("1000000"),
                true, 21.5, 650.0, "Dizel"
        );

        Hasar eskiHasar = new BoyaHasari(
                2011L, aracId, "Sol kapı",
                ParcaDurumu.BOYALI,
                LocalDate.now().minusDays(30),
                new BigDecimal("1000"),
                new BigDecimal("3"),
                new BigDecimal("500")
        );

        eskiHasar.setOdendi(true);

        Hasar yeniHasar = new ParcaDegisimi(
                2012L, aracId, "Sağ kapı",
                ParcaDurumu.DEGISEN,
                LocalDate.now(),
                new BigDecimal("1000"),
                new BigDecimal("4"),
                new BigDecimal("500"),
                new BigDecimal("8000")
        );

        try {
            // Araç kayıtlı değilken hasar eklenmemeli.
            assertThrows(
                    KayitBulunamadiException.class,
                    () -> servis.hasarEkle(yeniHasar)
            );

            merkez.aracEkle(arac);

            servis.hasarEkle(eskiHasar);
            servis.hasarEkle(yeniHasar);

            // İki hasar da geçmişte görünmeli.
            assertEquals(2, servis.hasarGecmisi(aracId).size());
            assertSame(yeniHasar, servis.hasarAra(2012L));

            // Ödenmiş hasar güncel maliyete eklenmemeli.
            assertEquals(
                    0,
                    new BigDecimal("11000").compareTo(
                            servis.guncelMaliyet(aracId)
                    )
            );

            // Hasar bilgilerini güncelle.
            Hasar guncelHasar = new ParcaDegisimi(
                    2012L, aracId, "Sağ kapı",
                    ParcaDurumu.DEGISEN,
                    LocalDate.now(),
                    new BigDecimal("1000"),
                    new BigDecimal("4"),
                    new BigDecimal("500"),
                    new BigDecimal("9000")
            );

            servis.hasarGuncelle(guncelHasar);

            assertEquals(2, servis.hasarGecmisi(aracId).size());
            assertSame(guncelHasar, servis.hasarAra(2012L));

            assertEquals(
                    0,
                    new BigDecimal("12000").compareTo(
                            servis.guncelMaliyet(aracId)
                    )
            );

            // Yeni hasarı sil.
            assertTrue(servis.hasarSil(2012L));
            assertEquals(1, servis.hasarGecmisi(aracId).size());

            assertEquals(
                    0,
                    BigDecimal.ZERO.compareTo(
                            servis.guncelMaliyet(aracId)
                    )
            );

        } finally {
            // Test bittikten sonra kayıtları temizle.
            merkez.hasarSil(2011L);
            merkez.hasarSil(2012L);
            merkez.aracSil(aracId);
        }
    }



}
