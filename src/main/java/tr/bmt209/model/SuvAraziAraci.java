package tr.bmt209.model;
import java.math.BigDecimal;
import tr.bmt209.exception.GecersizAracException;
import java.util.Set;
public class SuvAraziAraci extends Arac {
    //SUV ve arazi araçları için oluşturulmuştur 4x4 olup olmadığı ,yerden yüksekliği,bagaj
    // hacmi parametreleri ile ayrışır.
    //Özellikle elektrikliSUV diye oluşturulmadı ama yakıt tipinde elektrikli seçeneği de var.
    private boolean dortCeker;
    private double yerdenYukseklik;
    private double bagajHacmi;
    private String yakitTipi;
    private static final Set<String> YAKIT_TIPLERI = Set.of("Dizel","Benzin","LPG","Elektrik");

    public SuvAraziAraci(long aracId, String marka, String model,
                         int modelYili, int kilometre, BigDecimal piyasaDegeri,
                         boolean dortCeker, double yerdenYukseklik,
                         double bagajHacmi, String yakitTipi) {
        super(aracId, marka, model, modelYili, kilometre, piyasaDegeri);
        this.dortCeker = dortCeker;
        setYerdenYukseklik(yerdenYukseklik);
        setBagajHacmi(bagajHacmi);
        setYakitTipi(yakitTipi);
    }

    public boolean isDortCeker() {
        return dortCeker;
    }

    public void setDortCeker(boolean dortCeker) {
        this.dortCeker = dortCeker;
    }

    public double getYerdenYukseklik() {
        return yerdenYukseklik;
    }

    public final void setYerdenYukseklik(double yerdenYukseklik) {
        if(!Double.isFinite(yerdenYukseklik)||yerdenYukseklik<=0) {
            throw new GecersizAracException("Geçersiz yerden yükseklik");
        }

        this.yerdenYukseklik = yerdenYukseklik;
    }

    public double getBagajHacmi() {
        return bagajHacmi;
    }

    public final void setBagajHacmi(double bagajHacmi) {
        if(!Double.isFinite(bagajHacmi)||bagajHacmi<=0) {
            throw new GecersizAracException("Geçersiz bagaj hacmi degeri");
        }
        this.bagajHacmi = bagajHacmi;
    }
    public String getYakitTipi() {
        return yakitTipi;
    }
    public final void setYakitTipi(String yakitTipi) {
        if(yakitTipi!=null) {
            for(String tip : YAKIT_TIPLERI) {
                if(tip.equalsIgnoreCase(yakitTipi.trim())) {
                    this.yakitTipi = tip;
                    return;
                }

            }
        }
        throw new GecersizAracException("Yakit tipi");
    }
    @Override
    public String aracTuru(){
        return "SUV/Arazi Aracı";
    }
    @Override
    public String yakitTuru(){
        return yakitTipi;
    }
    public String cekisTuru(){
        return dortCeker ? "4x4":"4x2";
    }
    @Override
    public String toString(){
        return super.toString()+
                ", Çekiş tipi: "+cekisTuru()+
                ", Yerden yükseklik: "+yerdenYukseklik+"cm"+
                ", Bagaj hacmi: "+bagajHacmi+"L"+
                ", Yakıt tipi: "+yakitTipi;
    }
}
