package tr.bmt209;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.model.Arac;
import tr.bmt209.model.SuvAraziAraci;
import tr.bmt209.exception.GecersizAracException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import tr.bmt209.util.FiyatComparator;
import tr.bmt209.util.KilometreComparator;
import tr.bmt209.model.ElektrikliOtomobil;
import tr.bmt209.model.IctenYanmaliOtomobil;
import tr.bmt209.util.KoleksiyonUtil;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import java.util.HashSet;
import java.util.Set;
//test sınıfının başlangıcı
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
    }
    @Test
    void hashSetTesti(){
        Arac arac1 = aracOlustur(1001L,20000,"1500000");
        Arac arac2 = aracOlustur(1001L,30000,"2000000");

        Set<Arac> araclar = new HashSet<>();
        araclar.add(arac1);
        araclar.add(arac2);
        assertEquals(arac1,arac2);
        assertEquals(arac1.hashCode(),arac2.hashCode());
        assertEquals(1,araclar.size());
    }
    @Test
    void elektrikliOtomobilDogrulamaTesti(){
        ElektrikliOtomobil arac = new ElektrikliOtomobil(
                1002L,"Porsche","Taycan S4",
                2023,43569,new BigDecimal("8560000"),
                4,4,"Sedan",true,
                83.7,97,18.3,true);
        assertThrows(GecersizAracException.class, () ->{arac.setBataryaSagligi(-10);});
        assertThrows(GecersizAracException.class, () ->{arac.setBataryaSagligi(110);});
        assertThrows(GecersizAracException.class, () ->{arac.setBataryaKapasitesi(0);});
        assertThrows(GecersizAracException.class,()->arac.setEnerjiTuketimi(Double.NaN));
        assertEquals(97.0,arac.getBataryaSagligi());
        assertEquals(18.3,arac.getEnerjiTuketimi());
        assertTrue(arac.menzilHesapla()>0);
    }
    @Test
    void ictenYanmaliOtomobilTesti(){
        IctenYanmaliOtomobil arac = new IctenYanmaliOtomobil(
                1003L,"Audi","RS6 Avant",
                2020,67593,new BigDecimal("11430000"),
                5,5,"Station Wagon",true,
                3996,600,18.3,73,"Benzin"

        );
        assertThrows(GecersizAracException.class, () ->{arac.setMotorHacmi(-100);});
        assertThrows(GecersizAracException.class, () ->{arac.setYakitTuketimi(0);});
        assertThrows(GecersizAracException.class, () ->{
            arac.setDepoKapasitesi(Double.POSITIVE_INFINITY);});
        assertThrows(GecersizAracException.class, () ->{arac.setYakitTipi("Elektrik");});
        assertEquals(18.3,arac.getYakitTuketimi());
        assertEquals(73.0,arac.getDepoKapasitesi());
        assertEquals("Benzin",arac.getYakitTipi());
        assertTrue(arac.menzilHesapla()>0);
    }
    @Test
    void suvDogrulamaTesti(){
        SuvAraziAraci suv = (SuvAraziAraci) aracOlustur(1004L,30000,"4230000");
        assertThrows(GecersizAracException.class,()->suv.setYerdenYukseklik(-5));
        assertThrows(GecersizAracException.class,()->suv.setBagajHacmi(0));
        assertThrows(GecersizAracException.class,()-> suv.setYakitTipi(null));
        assertThrows(GecersizAracException.class,()-> suv.setYakitTipi("Geçersiz"));
        assertEquals("Dizel",suv.getYakitTipi());
        assertEquals(650.0,suv.getBagajHacmi());

    }
    @Test
    void aracGuncellemeTesti(){
        Arac arac = aracOlustur(1001L,30000,"2500000");
        merkez.aracEkle(arac);
        Arac guncel = aracOlustur(1001L,40000,"2300000");
        merkez.aracGuncelle(guncel);
        assertSame(guncel,merkez.aracAra(1001L));
        assertEquals(40000,merkez.aracAra(1001L).getKilometre());

    }
    @Test
    void aracSilmeTesti(){
        merkez.aracEkle(aracOlustur(1001L,30000,"2500000"));
        assertTrue(merkez.aracSil(1001L));
        assertNull(merkez.aracAra(1001L));
        assertFalse(merkez.aracSil(1001L));

    }
    @Test
    void aracFiltrelemeTesti(){
        List<Arac> araclar = new ArrayList<>();
        araclar.add(aracOlustur(1001L,30000,"2500000"));
        araclar.add(new IctenYanmaliOtomobil(
                1002L,"Audi","RS6 Avant",
                2020,23400,new BigDecimal("12450000"),
                5,5,"Station Wagon",true,
                3996,600,18.3,73,"Benzin"
        ));
        List<SuvAraziAraci> sonuc = KoleksiyonUtil.tureGoreFiltrele(
                araclar,SuvAraziAraci.class
        );
        assertEquals(1,sonuc.size());
        assertEquals(1001L,sonuc.get(0).getAracId());
    }
}//Sınıf kapanış parantezi


