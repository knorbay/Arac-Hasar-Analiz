package tr.bmt209.model;
import java.math.BigDecimal;

public abstract class Arac implements Comparable<Arac> {
    //Tüm sınıfların atasınıfı olacak
    private final long aracId;
    private String marka;
    private String model;
    private int modelYili;
    private int kilometre;
    private BigDecimal piyasaDegeri;

    protected Arac(long aracId, String marka, String model,
                   int modelYili,int kilometre, BigDecimal piyasaDegeri) {
        this.aracId = aracId;
        this.marka = marka;
        this.model = model;
        this.modelYili = modelYili;
        this.kilometre = kilometre;
        this.piyasaDegeri = piyasaDegeri;
    }
    protected Arac(long aracId,String marka,String model,
                   int modelYili,BigDecimal piyasaDegeri) {
        this(aracId, marka, model,modelYili,0,piyasaDegeri);
    }
    public abstract String aracTuru();

    public abstract String yakitTuru();

    public long getAracId() {
        return aracId;
    }
    public String getMarka() {
        return marka;
    }
    public String getModel() {
        return model;
    }
    public int getModelYili() {
        return modelYili;
    }
    public int getKilometre() {
        return kilometre;
    }
    public BigDecimal getPiyasaDegeri() {
        return piyasaDegeri;
    }
    public void setMarka(String marka) {
        this.marka = marka;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public void setModelYili(int modelYili) {
        this.modelYili = modelYili;
    }
    public void setKilometre(int kilometre) {
        this.kilometre = kilometre;
    }
    public void setPiyasaDegeri(BigDecimal piyasaDegeri) {
        this.piyasaDegeri = piyasaDegeri;
    }
    @Override
    public int compareTo(Arac arac) {
        return Long.compare(this.aracId, arac.getAracId());
    }
    @Override
    public boolean equals(Object nesne) {
        if (this == nesne) return true;
        if(!(nesne instanceof Arac diger)) return false;
        return aracId == diger.aracId;
    }
    @Override
    public int hashCode() {
        return Long.hashCode(aracId);
    }
    @Override
    public String toString() {
        return "Araç ID: " + aracId +
                ", Marka: " + marka+
                ", Model: " + model+
                ", Model Yılı: "+modelYili+
                ", Kilometre: "+kilometre+"km"+
                ", Piyasadegeri: "+piyasaDegeri+"TL";

    }
}
