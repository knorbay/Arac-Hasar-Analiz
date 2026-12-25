package tr.bmt209;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.exception.GecersizAracException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import tr.bmt209.util.FiyatComparator;
import tr.bmt209.util.KilometreComparator;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

class KayitMerkeziTest {
    private final KayitMerkezi merkez = KayitMerkezi.getInstance();
    private Arac aracOlustur(long id,int km,String fiyat){
        return new SuvAraziAraci(id,"BMW","X5",
                2022,km,new BigDecimal(fiyat),
                true,21.5,650.0,
                "Dizel");
    }
    @AfterEach
    void temizle(){
        merkez.aracSil(1001L);
    }
    @Test
    void aracEklemeTesti(){
        Arac arac = aracOlustur(1001L,45000,"2500000");
        merkez.aracEkle(arac);
        assertSame(arac,merkez.aracAra(1001L));
    }
    @Test
    void tekrarliIdTesti(){
        Arac arac = aracOlustur(1001L,45000,"2500000");
        merkez.aracEkle(arac);
        assertThrows(IllegalArgumentException.class, () -> merkez.aracEkle(arac));
    }
    @Test
    void hataliKilometreTesti(){
        assertThrows(GecersizAracException.class, () ->{
            Arac arac = aracOlustur(1001L,-100,"2500000");
        merkez.aracEkle(arac);
        });
    }
    @Test
    void fiyatSiralamaTesti(){
        List<Arac> araclar = new ArrayList<>();
        araclar.add(aracOlustur(1L,20000,"3000000"));
        araclar.add(aracOlustur(2L,50000,"1000000"));
        araclar.sort(new FiyatComparator());
        assertEquals(2L,araclar.get(0).getAracId());
        assertEquals(1L,araclar.get(1).getAracId());
    }
    @Test
    void kilometreSiralamaTesti(){
        List<Arac> araclar = new ArrayList<>();
        araclar.add(aracOlustur(1L,80000,"3000000"));
        araclar.add(aracOlustur(2L,20000,"3000000"));
        araclar.sort(new KilometreComparator());
        assertEquals(2L,araclar.get(0).getAracId());
        assertEquals(1L,araclar.get(1).getAracId());
    }
    @Test
    void nullModelYiliTesti(){
        Arac arac = aracOlustur(1001L,20000,"1500000");
        assertThrows(GecersizAracException.class, () ->arac.setModelYili(null));
    }//son testin kapanış parantezi
}//Sınıf kapanış parantezi


