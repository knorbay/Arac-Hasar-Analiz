package tr.bmt209.model;
import java.math.BigDecimal;
public class SuvAraziAraci extends Arac {
    private boolean dortCeker;
    private double yerdenYukseklik;
    private double bagajHacmi;
    private String yakitTipi;

    public SuvAraziAraci(long aracId, String marka, String model,
                         int modelYili, int kilometre, BigDecimal piyasaDegeri,
                         boolean dortCeker, double yerdenYukseklik,
                         double bagajHacmi, String yakitTipi) {
        super(aracId, marka, model, modelYili, kilometre, piyasaDegeri);
        this.dortCeker = dortCeker;
        this.yerdenYukseklik = yerdenYukseklik;
        this.bagajHacmi = bagajHacmi;
        this.yakitTipi = yakitTipi;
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

    public void setYerdenYukseklik(double yerdenYukseklik) {
        this.yerdenYukseklik = yerdenYukseklik;
    }

    public double getBagajHacmi() {
        return bagajHacmi;
    }

    public void setBagajHacmi(double bagajHacmi) {
        this.bagajHacmi = bagajHacmi;
    }
    public String getYakitTipi() {
        return yakitTipi;
    }
    public void setYakitTipi(String yakitTipi) {
        this.yakitTipi = yakitTipi;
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
