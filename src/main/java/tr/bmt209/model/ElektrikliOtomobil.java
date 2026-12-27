package tr.bmt209.model;
import java.math.BigDecimal;
import tr.bmt209.exception.GecersizAracException;
public class ElektrikliOtomobil extends Otomobil{
    //Fosil yakıt kullanmayan elektrikli motor kullanan araçlar için oluşturulan sınıftır
    //batarya sağlığı,kapasitesi ; enerji tüketimi ve hızlı şarj desteği parametreleriyle ayrışır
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
        setBataryaKapasitesi(bataryaKapasitesi);
        setBataryaSagligi(bataryaSagligi);
        setEnerjiTuketimi(enerjiTuketimi);
        this.hizliSarjDestegi = hizliSarjDestegi;
    }
    public double getBataryaKapasitesi() {
        return bataryaKapasitesi;
    }
    public final void setBataryaKapasitesi(double bataryaKapasitesi) {
        if (!Double.isFinite(bataryaKapasitesi)||bataryaKapasitesi <= 0) {
            throw new GecersizAracException("Geçersiz batarya kapasitesi");
        }
        this.bataryaKapasitesi = bataryaKapasitesi;
    }
    public double getBataryaSagligi() {
        return bataryaSagligi;
    }
    public final void setBataryaSagligi(double bataryaSagligi) {
        if(!Double.isFinite(bataryaSagligi)||bataryaSagligi < 0||bataryaSagligi>100) {
            throw new GecersizAracException("Geçersiz batarya sağlığı");
        }
        this.bataryaSagligi = bataryaSagligi;
    }
    public double getEnerjiTuketimi() {

        return enerjiTuketimi;
    }
    public final void setEnerjiTuketimi(double enerjiTuketimi) {
        if(!Double.isFinite(enerjiTuketimi)||enerjiTuketimi<=0) {
            throw new GecersizAracException("Geçersiz enerji tüketimi");
        }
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
