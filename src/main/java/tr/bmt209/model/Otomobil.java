package tr.bmt209.model;
import tr.bmt209.exception.GecersizAracException;

import java.math.BigDecimal;
public abstract class Otomobil extends Arac implements OtomobilOzellikleri{
    //Otomobillerin elektrikli ve ictenyanmali olarak iki farklı dalının
    //özelliklerini tanımlayan soyut sınıftır.
    private int kapiSayisi;
    private int koltukSayisi;
    private String kasaTipi;
    private boolean otomatikVites;

    protected Otomobil(long aracId,String marka,String model,
                    int modelYili, int kilometre,BigDecimal piyasaDegeri,
                    int kapiSayisi, int koltukSayisi, String kasaTipi,
                    boolean otomatikVites) {
        super(aracId,marka,model,modelYili,kilometre,piyasaDegeri);
        setKapiSayisi(kapiSayisi);
        setKoltukSayisi(koltukSayisi);
        setKasaTipi(kasaTipi);
        this.otomatikVites = otomatikVites;
    }
    public int getKapiSayisi() {
        return kapiSayisi;
    }
    public final void setKapiSayisi(int kapiSayisi) {
        if (kapiSayisi <= 0) {throw new GecersizAracException("Geçeriz kapı sayısı");
        }
        this.kapiSayisi = kapiSayisi;
    }
    public int getKoltukSayisi() {
        return koltukSayisi;
    }
    public final void setKoltukSayisi(int koltukSayisi) {
        if(koltukSayisi <= 0) {throw new GecersizAracException("Geçersiz koltuk sayısı");
        }
        this.koltukSayisi = koltukSayisi;
    }
    public String getKasaTipi() {
        return kasaTipi;
    }
    public final void setKasaTipi(String kasaTipi) {
        if(kasaTipi == null || kasaTipi.isBlank()) {
            throw new GecersizAracException("Geçersiz kasa tipi");
        }
        this.kasaTipi = kasaTipi;
    }
    public boolean isOtomatikVites() {
        return otomatikVites;
    }
    public void setOtomatikVites(boolean otomatikVites) {
        this.otomatikVites = otomatikVites;
    }
    @Override
    public abstract double menzilHesapla();
    @Override
    public abstract String yakitTuru();
    @Override
    public String aracTuru(){
        return "Otomobil";
    }
    @Override
    public String vitesTuru(){
        return otomatikVites ?"Otomatik":"Manuel";
    }
    @Override
    public String toString(){
        return super.toString() +
                ", Kapı sayısı: " + kapiSayisi+
                ", Koltuk sayısı" + koltukSayisi+
                ", Kasa tipi: " + kasaTipi+
                ", Vites tipi: " + vitesTuru();
    }

}