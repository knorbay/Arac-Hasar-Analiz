package tr.bmt209.model;
import java.math.BigDecimal;
public abstract class Otomobil extends Arac {
    private int kapiSayisi;
    private int koltukSayisi;
    private String kasaTipi;
    private boolean otomatikVites;

    protected Otomobil(long aracId,String marka,String model,
                    int modelYili, int kilometre,BigDecimal piyasaDegeri,
                    int kapiSayisi, int koltukSayisi, String kasaTipi,
                    boolean otomatikVites) {
        super(aracId,marka,model,modelYili,kilometre,piyasaDegeri);
        this.kapiSayisi = kapiSayisi;
        this.koltukSayisi = koltukSayisi;
        this.kasaTipi = kasaTipi;
        this.otomatikVites = otomatikVites;
    }
    public int getKapiSayisi() {
        return kapiSayisi;
    }
    public void setKapiSayisi(int kapiSayisi) {
        this.kapiSayisi = kapiSayisi;
    }
    public int getKoltukSayisi() {
        return koltukSayisi;
    }
    public void setKoltukSayisi(int koltukSayisi) {
        this.koltukSayisi = koltukSayisi;
    }
    public String getKasaTipi() {
        return kasaTipi;
    }
    public void setKasaTipi(String kasaTipi) {
        this.kasaTipi = kasaTipi;
    }
    public boolean isOtomatikVites() {
        return otomatikVites;
    }
    public void setOtomatikVites(boolean otomatikVites) {
        this.otomatikVites = otomatikVites;
    }
    public abstract double menzilHesapla();
    @Override
    public abstract String yakitTuru();
    @Override
    public String aracTuru(){
        return "Otomobil";
    }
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