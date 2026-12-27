package tr.bmt209.service;
import java.math.BigDecimal;
import java.util.Objects;
import tr.bmt209.exception.KayitBulunamadiException;
//Degerleme servisinden gelen bilgilerle aracın risk,
//ekonomik farkı ve toplam alım maaliyetini hesaplar
public final class AlimAnalizi {
    private final DegerlemeServisi degerleme;
    private final BigDecimal istenilenFiyat;
    private final BigDecimal onarimMaliyeti;
    public AlimAnalizi(final DegerlemeServisi degerleme,
                       BigDecimal istenilenFiyat,long aracId)
            throws KayitBulunamadiException{
        this.degerleme = Objects.requireNonNull(degerleme);
        if(degerleme.getAracId()!=aracId){
            throw new IllegalArgumentException("Değerleme ve araç ID'si uyuşmuyor");
        }
        if(istenilenFiyat==null||istenilenFiyat.signum()<=0){
            throw new IllegalArgumentException("Geçersiz satış fiyatı");
        }
        this.istenilenFiyat = istenilenFiyat;
        this.onarimMaliyeti = new HasarServisi().guncelMaliyet(aracId);
    }
    public BigDecimal onarimMaliyeti() {
        return onarimMaliyeti;
    }
    public BigDecimal toplamAlimMaliyeti() {
        return istenilenFiyat.add(onarimMaliyeti);
    }
    public BigDecimal maliyetFarki(){
        return degerleme.duzeltilmisDeger().subtract(toplamAlimMaliyeti());
    }
    public String riskDurumu(){
        if(degerleme.yapisalHasarVarMi())
        {
            return "Yüksek riskli, yapısal hasar var";
        }
        int fark = maliyetFarki().signum();
        if(fark<0){
            return "Ekonomik açıdan dezavantajlı";
        }
        if(fark==0){
            return "Maliyet ve düzeltilmiş değer eşit";
        }
        return "Ekonomik açıdan avantajlı";
    }
}
