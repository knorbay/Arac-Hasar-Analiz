package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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

}
