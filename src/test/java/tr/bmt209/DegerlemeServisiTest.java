package tr.bmt209;
import  org.junit.jupiter.api.Test;
import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.model.hasar.Hasar;
import tr.bmt209.model.hasar.HasarTuru;
import tr.bmt209.model.hasar.ParcaDurumu;
import tr.bmt209.service.DegerlemeServisi;

import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
class DegerlemeServisiTest {
    private Arac aracOlustur(int yas,int km){
        return new SuvAraziAraci(
                1616L,"Nissan","Qasqhai",
                Year.now().getValue()-yas,km,new BigDecimal(2134000),
                false,21.5,470.0,"benzin"
        );
    }
    private  Hasar hasarOlustur(long kayitID,long aracID,HasarTuru tur,ParcaDurumu durum){
        return new Hasar(kayitID,aracID,"kaput",durum){
            @Override
            public HasarTuru tur(){
                return tur;
            }
            @Override
            public String riskNotu(){
                return "Test hasarı";
            }
            @Override
            public BigDecimal parcaTutari(){
                return BigDecimal.ZERO;
            }
            @Override
            public BigDecimal iscilikTutari(){
                return BigDecimal.ZERO;
            }
        };
    }
    @Test
    void degerKaybiTesti(){
        Hasar hasar = hasarOlustur(
                1L,1616L,HasarTuru.MEKANIK,
                ParcaDurumu.DUZELTILMIS
        );
        DegerlemeServisi servis = new DegerlemeServisi(
                aracOlustur(3,50000),List.of(hasar)
        );
        assertEquals(new BigDecimal("53350.00"),servis.degerKaybi());
        assertEquals(new BigDecimal("2080650.00"),servis.duzeltilmisDeger());
    }
    @Test
    void yasVeKilometreTesti(){
        Hasar hasar = hasarOlustur(
                1L,1616,HasarTuru.DEGISIM,
                ParcaDurumu.DEGISEN
        );
        DegerlemeServisi servis = new DegerlemeServisi(aracOlustur(
                8,150000),List.of(hasar));
        assertEquals(new BigDecimal("58044.80"),servis.degerKaybi());
    }
    @Test
    void gecmisHasarEtkisiTesti(){
        Hasar ilk= hasarOlustur(
                1L,1616L,HasarTuru.BOYA,
                ParcaDurumu.BOYALI
        );
        Hasar ikinci = hasarOlustur(2L,1616L,
                HasarTuru.BOYA,ParcaDurumu.BOYALI);
        DegerlemeServisi servis = new DegerlemeServisi(aracOlustur(
                3,60500),List.of(ilk,ikinci));
        assertEquals(new BigDecimal("53350.00"),servis.degerKaybi());
    }
    @Test
    void farkliAracHasarTesti(){
        Hasar hasar = hasarOlustur(1L,9999L,
                HasarTuru.YAPISAL,ParcaDurumu.HASARLI);

        DegerlemeServisi servis = new DegerlemeServisi( aracOlustur(3,57000),List.of(hasar));
        assertEquals(new BigDecimal("0.00"),servis.degerKaybi());
        assertFalse(servis.yapisalHasarVarMi());
    }
    @Test
    void azamiKayipOranİTesti(){
        List<Hasar> hasarlar = new ArrayList<>();
        for(int i =1; i <=10 ;i++){
            hasarlar.add(hasarOlustur(i,1616L, HasarTuru.YAPISAL,ParcaDurumu.HASARLI));

        }
        DegerlemeServisi servis = new DegerlemeServisi(aracOlustur(
                3,56000),hasarlar);
        assertEquals(0,BigDecimal.ONE.compareTo(servis.kayipOrani()));
        assertEquals(new BigDecimal("0.00"),servis.duzeltilmisDeger());
        assertTrue(servis.yapisalHasarVarMi());
    }
    @Test
    void hasarsizAracTesti(){
        DegerlemeServisi servis = new DegerlemeServisi(aracOlustur(
                3,50000),List.of()
        );
        assertEquals(new BigDecimal("0.00"),servis.degerKaybi());
        assertEquals(new BigDecimal("2134000.00"),servis.duzeltilmisDeger());
    }

}
