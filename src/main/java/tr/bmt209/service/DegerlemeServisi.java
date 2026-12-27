package tr.bmt209.service;
import tr.bmt209.model.Arac;
import tr.bmt209.model.hasar.Hasar;
import tr.bmt209.model.Degerlenebilir;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Year;
import java.util.List;
import java.util.Objects;
//Aracın bilgilerini alıp değer değişimi olup olmadığını hesaplar ve değer değişimi varsa
//Bununda kaybını hesaplar sonrasında en son değerini verir yine tahmini olarak
public final class DegerlemeServisi implements Degerlenebilir {
    private static final BigDecimal AZAMI_ORAN=BigDecimal.ONE;
    private static final BigDecimal GECMIS_KATSAYISI=new BigDecimal("0.005");
    private final Arac arac;
    private final List<Hasar> hasarlar;
    public DegerlemeServisi(Arac arac,List<Hasar> hasarlar) {
        this.arac= Objects.requireNonNull(arac);
        this.hasarlar = List.copyOf(hasarlar).stream().
        filter(h -> h.getAracId()==arac.getAracId()).toList();
    }
    @Override
    public BigDecimal piyasaDegeri(){
        return arac.getPiyasaDegeri();
    }
    public BigDecimal kayipOrani(){
        //aracın yaşı,kilometresi ve hasarlarına göre kayıp oranı hesaplar
        BigDecimal toplam = BigDecimal.ZERO;
        for (Hasar hasar : hasarlar) {
            toplam = toplam.add(hasarOrani(hasar));

        }
        if(hasarlar.size()>1){
            toplam = toplam.add(GECMIS_KATSAYISI.multiply(
                    BigDecimal.valueOf(hasarlar.size()-1)));
        }
        toplam = toplam.multiply(yasKatsayisi().multiply(kilometreKatsayisi()));
        return toplam.min(AZAMI_ORAN);
    }
    private BigDecimal hasarOrani(Hasar hasar){
        BigDecimal temel = switch (hasar.tur()){
            case BOYA -> new BigDecimal("0.01");
            case DEGISIM ->  new BigDecimal("0.03");
            case MEKANIK ->  new BigDecimal("0.02");
            case YAPISAL ->   new BigDecimal("0.10");
        };
        BigDecimal ek = switch (hasar.getDurum()){
            case ORIJINAL,BOYALI-> BigDecimal.ZERO;
            case DEGISEN -> new BigDecimal("0.01");
            case DUZELTILMIS -> new BigDecimal("0.005");
            case HASARLI -> new BigDecimal("0.04");
        };
        return temel.add(ek);
    }
    private BigDecimal yasKatsayisi(){
        int yas = Year.now().getValue() - arac.getModelYili();

        if(yas<=5){
            return BigDecimal.ONE;
        }
        if(yas<=10){
            return new BigDecimal("0.85");
        }
        return new BigDecimal("0.65");
    }
    private BigDecimal kilometreKatsayisi(){
        int km = arac.getKilometre();
        if(km<=100000){
            return BigDecimal.ONE;
        }
        if(km<=200000){
            return new BigDecimal("0.80");
        }
        return new BigDecimal("0.65");
    }
    @Override
    public BigDecimal degerKaybi(){
        //Hesaplanan kayıp oranını para ile göstermek için dönüştürür
        return piyasaDegeri().multiply(
                kayipOrani()).setScale(2, RoundingMode.HALF_UP);
    }
    @Override
    public BigDecimal duzeltilmisDeger(){
        //Deger kaybını piyasa değerinden çıkarır
        return piyasaDegeri().subtract(
                degerKaybi()).setScale(2, RoundingMode.HALF_UP);
    }
    public boolean yapisalHasarVarMi(){
        //aracın yapısal hasarı var mı onu kontrol eder
        return hasarlar.stream().anyMatch(
                h -> h.tur() == tr.bmt209.model.hasar.HasarTuru.YAPISAL);
    }
    public long getAracId(){
        return arac.getAracId();
    }
}

