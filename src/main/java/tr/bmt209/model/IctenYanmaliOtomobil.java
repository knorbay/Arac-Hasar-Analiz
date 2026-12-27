package tr.bmt209.model;

import java.math.BigDecimal;
import tr.bmt209.exception.GecersizAracException;
import java.util.Set;
public class IctenYanmaliOtomobil extends Otomobil{
    //İçten yanmalı motora sahip arabalar için oluşturulan sınıftır
    //motor hacmi,gücü ve de yakıt tipi ve tüketimi parametreleri özelinde ayrışır
    private int motorHacmi;
    private int motorGucu;
    private double yakitTuketimi;
    private double depoKapasitesi;
    private String yakitTipi;
    private static final Set<String> YAKIT_TIPLERI=Set.of("Dizel","Benzin","LPG");
    public IctenYanmaliOtomobil(long aracId, String marka, String model,
                                int modelYili, int kilometre, BigDecimal piyasaDegeri,
                                int kapiSayisi, int koltukSayisi, String kasaTipi,
                                boolean otomatikVites, int motorHacmi, int motorGucu,
                                double yakitTuketimi, double depoKapasitesi, String yakitTipi) {
        super(aracId,marka,model,modelYili,kilometre,
                piyasaDegeri,kapiSayisi,koltukSayisi,
                kasaTipi,otomatikVites);
        setMotorHacmi(motorHacmi);
        setMotorGucu(motorGucu);
        setYakitTuketimi(yakitTuketimi);
        setDepoKapasitesi(depoKapasitesi);
        setYakitTipi(yakitTipi);
    }
    public int getMotorHacmi() {
        return motorHacmi;
    }
    public final void setMotorHacmi(int motorHacmi) {
        if(motorHacmi<=0){
            throw new GecersizAracException("Geçersiz motor hacmi");
        }
        this.motorHacmi = motorHacmi;
    }
    public int getMotorGucu() {
        return motorGucu;
    }
    public final void setMotorGucu(int motorGucu) {
        if(motorGucu<=0){
            throw new GecersizAracException("Geçersiz motor gücü");
        }
        this.motorGucu = motorGucu;
    }
    public double getYakitTuketimi() {
        return yakitTuketimi;
    }
    public final void setYakitTuketimi(double yakitTuketimi) {
        if(!Double.isFinite(yakitTuketimi)||yakitTuketimi<=0){
            throw new GecersizAracException("Geçersiz yakıt tüketimi");
        }
        this.yakitTuketimi = yakitTuketimi;
    }
    public double getDepoKapasitesi() {
        return depoKapasitesi;
    }
    public final void setDepoKapasitesi(double depoKapasitesi) {
        if(!Double.isFinite(depoKapasitesi)||depoKapasitesi<=0){
            throw new GecersizAracException("Geçersiz depo kapasitesi");
        }
        this.depoKapasitesi = depoKapasitesi;
    }
    public String getYakitTipi() {
        return yakitTipi;
    }
    public final void setYakitTipi(String yakitTipi) {
        if(yakitTipi!=null){
            for(String tip: YAKIT_TIPLERI){
                if(tip.equalsIgnoreCase(yakitTipi.trim())){
                    this.yakitTipi = tip;
                    return;
                }
            }
        }
        throw new GecersizAracException("Yakit tipi ");
    }
    @Override
    public String aracTuru(){
        return switch (yakitTipi) {
            case "Benzin" -> "Benzinli Otomobil";
            case "Dizel" -> "Dizel Otomobil";
            case "LPG" -> "LPG'li Otomobil";
            default -> "İçten Yanmalı Otomobil";
        };
    }
    @Override
    public String yakitTuru(){
        return yakitTipi;
    }
    @Override
    public double menzilHesapla(){
        if(yakitTuketimi<=0||depoKapasitesi<=0) return 0;
        return (depoKapasitesi/yakitTuketimi)*100;
    }
    @Override
    public String toString() {
        return super.toString()+
                ", Motor hacmi: "+ motorHacmi+"cc"+
                ", Motor gücü: "+ motorGucu+"HP"+
                ", Yakıt tipi: "+yakitTipi+
                ", Yakıt tüketimi: "+yakitTuketimi+"L/100 km"+
                ", Depo kapasitesi: "+depoKapasitesi+"L"+
                ", Tahmini Menzil: "+menzilHesapla()+"km";

    }
}
