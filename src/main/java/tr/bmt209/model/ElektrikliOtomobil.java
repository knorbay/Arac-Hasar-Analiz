package tr.bmt209.model;
import java.math.BigDecimal;
public class ElektrikliOtomobil extends Otomobil{
    private double bataryaKapasitesi;
    private double bataryaSagligi;
    private double enerjiTuketimi;
    private boolean hizliSarjDestegi;

    public ElektrikliOtomobil(long aracId,String marka,String model,
                              int modelYili,int kilometre,BigDecimal piyasaDegeri,
                              int kapiSayisi,int koltukSayisi,String kasaTipi,
                              boolean otomatikVites,double bataryaKapasitesi,
                              double bataryaSagligi,double enerjiTuketimi,
                              boolean hizliSarjDestegi) {
        super(aracId,marka,model,modelYili,kilometre,
                piyasaDegeri,kapiSayisi,koltukSayisi,kasaTipi,
                otomatikVites
        );
        this.bataryaKapasitesi = bataryaKapasitesi;
        this.bataryaSagligi = bataryaSagligi;
        this.enerjiTuketimi = enerjiTuketimi;
        this.hizliSarjDestegi = hizliSarjDestegi;
    }
    public double getBataryaKapasitesi() {
        return bataryaKapasitesi;
    }
    public void setBataryaKapasitesi(double bataryaKapasitesi) {
        this.bataryaKapasitesi = bataryaKapasitesi;
    }
    public double getBataryaSagligi() {
        return bataryaSagligi;
    }
    public void setBataryaSagligi(double bataryaSagligi) {
        this.bataryaSagligi = bataryaSagligi;
    }
    public double getEnerjiTuketimi() {
        return enerjiTuketimi;
    }
    public void setEnerjiTuketimi(double enerjiTuketimi) {
        this.enerjiTuketimi = enerjiTuketimi;
    }

    public boolean isHizliSarjDestegi() {
        return hizliSarjDestegi;
    }
    public void setHizliSarjDestegi(boolean hizliSarjDestegi) {
        this.hizliSarjDestegi = hizliSarjDestegi;
    }
    @Override
    public String aracTuru(){
        return "Elektrikli Otomobil";
    }
    @Override
    public String yakitTuru(){
        return "Elektrik";
    }
    @Override
    public double menzilHesapla(){
        if(enerjiTuketimi<=0||bataryaKapasitesi<=0||bataryaSagligi<=0||bataryaSagligi>100){
            return 0;
        }
        return bataryaKapasitesi*(bataryaSagligi/100)/enerjiTuketimi*100;
    }
    @Override
    public String toString(){
        return super.toString()+
                ", Batarya kapasitesi: "+bataryaKapasitesi+"kWh"+
                ", Batarya saglığı: % "+bataryaSagligi+
                ", Enerji tüketimi: "+enerjiTuketimi+"kWh/100 km"+
                ", Tahmini Menzil: "+menzilHesapla()+"km"+
                ", Hızlı şarj desteği: "+(hizliSarjDestegi?"Var":"Yok");

    }
}
