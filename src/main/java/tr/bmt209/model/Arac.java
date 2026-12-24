package tr.bmt209.model;
import java.math.BigDecimal;
import java.time.Year;
import tr.bmt209.exception.GecersizAracException;

import javax.crypto.spec.GCMParameterSpec;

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
        if(aracId <= 0) {
            throw new GecersizAracException("Geçersiz araç IDsi");
        }
        this.aracId = aracId;
        setMarka(marka);
        setModel(model);
        setModelYili(modelYili);
        setKilometre(kilometre);
        setPiyasaDegeri(piyasaDegeri);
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
    public final void setMarka(String marka) {
        if (marka == null ||marka.isBlank()) {
            throw new GecersizAracException("Marka boş olamaz");

        }
        this.marka = marka;
    }
    public final void setModel(String model) {
        if (model == null ||model.isBlank()) {
            throw new GecersizAracException("Model boş olamaz");
        }
        this.model = model;
    }
    public final void setModelYili(Integer modelYili) {
        if (modelYili < 1886 || modelYili >= Year.now().getValue()+1|| modelYili == null) {
            throw new GecersizAracException("Geçersiz model yılı");
        }
        this.modelYili = modelYili;
    }
    public final void setKilometre(Integer kilometre) {
        if(kilometre == null||kilometre<0) {
            throw new GecersizAracException("Kilometre en az 0 olabilir");
        }
        this.kilometre = kilometre;
    }
    public final void setPiyasaDegeri(BigDecimal piyasaDegeri) {
        if (piyasaDegeri == null||piyasaDegeri.signum()<=0) {
            throw new GecersizAracException("Geçersiz piyasa değeri");
        }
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
