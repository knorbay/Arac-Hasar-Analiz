package tr.bmt209.model;

public enum AracTuru {
    ICTENYANMALI("İçten Yanmalı Otomobil"),
    ELEKTRIKLI("Elektrikli Otomobil"),
    SUV_ARAZİ("Suv/Arazi Aracı");
    private final String aciklama;
    AracTuru(String aciklama){
        this.aciklama = aciklama;
    }
    public String getAciklama(){
        return aciklama;
    }

    @Override
    public String toString() {
        return aciklama;
    }
}
