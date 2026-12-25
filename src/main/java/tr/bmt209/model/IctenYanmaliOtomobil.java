package tr.bmt209.model;

import java.math.BigDecimal;

public class IctenYanmaliOtomobil extends Otomobil{
    private int motorHacmi;
    private int motorGucu;
    private double yakitTuketimi;
    private double depoKapasitesi;
    private String yakitTipi;
    public IctenYanmaliOtomobil(long aracId, String marka, String model,
                                int modelYili, int kilometre, BigDecimal piyasaDegeri,
                                int kapiSayisi, int koltukSayisi, String kasaTipi,
                                boolean otomatikVites, int motorHacmi, int motorGucu,
                                double yakitTuketimi, double depoKapasitesi, String yakitTipi) {
        super(aracId,marka,model,modelYili,kilometre,
                piyasaDegeri,kapiSayisi,koltukSayisi,
                kasaTipi,otomatikVites);
        this.motorHacmi = motorHacmi;
        this.motorGucu = motorGucu;
        this.yakitTuketimi = yakitTuketimi;
        this.depoKapasitesi = depoKapasitesi;
        this.yakitTipi = yakitTipi;
    }
    public int getMotorHacmi() {
        return motorHacmi;
    }
    public void setMotorHacmi(int motorHacmi) {
        this.motorHacmi = motorHacmi;
    }
    public int getMotorGucu() {
        return motorGucu;
    }
    public void setMotorGucu(int motorGucu) {
        this.motorGucu = motorGucu;
    }
    public double getYakitTuketimi() {
        return yakitTuketimi;
    }
    public void setYakitTuketimi(double yakitTuketimi) {
        this.yakitTuketimi = yakitTuketimi;
    }
    public double getDepoKapasitesi() {
        return depoKapasitesi;
    }
    public void setDepoKapasitesi(double depoKapasitesi) {
        this.depoKapasitesi = depoKapasitesi;
    }
    public String getYakitTipi() {
        return yakitTipi;
    }
    public void setYakitTipi(String yakitTipi) {
        this.yakitTipi = yakitTipi;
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
