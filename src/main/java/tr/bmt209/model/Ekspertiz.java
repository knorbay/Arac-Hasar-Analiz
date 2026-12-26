package tr.bmt209.model;

import java.time.LocalDate;
import tr.bmt209.util.TarihAraci;

// Araca ait ekspertiz bilgilerini tutar.
public class Ekspertiz {

    private final long kayitId;
    private final long aracId;

    private LocalDate tarih;
    private String uzmanAdi;
    private String sonuc;

    public Ekspertiz(long kayitId, long aracId,
                     LocalDate tarih, String uzmanAdi,
                     String sonuc) {

        if (kayitId <= 0 || aracId <= 0) {
            throw new IllegalArgumentException(
                    "ID değerleri pozitif olmalıdır."
            );
        }

        this.kayitId = kayitId;
        this.aracId = aracId;

        setTarih(tarih);
        setUzmanAdi(uzmanAdi);
        setSonuc(sonuc);
    }

    //get set metotları
    public long getKayitId() {
        return kayitId;
    }

    public long getAracId() {
        return aracId;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public String getUzmanAdi() {
        return uzmanAdi;
    }

    public String getSonuc() {
        return sonuc;
    }

    // Ekspertiz tarihi gelecekte olamaz.
    public void setTarih(LocalDate tarih) {
        if (tarih == null || TarihAraci.gelecekteMi(tarih)) {
            throw new IllegalArgumentException(
                    "Geçersiz ekspertiz tarihi."
            );
        }

        this.tarih = tarih;
    }

    public void setUzmanAdi(String uzmanAdi) {
        if (uzmanAdi == null || uzmanAdi.isBlank()) {
            throw new IllegalArgumentException(
                    "Uzman adı boş olamaz."
            );
        }

        this.uzmanAdi = uzmanAdi.trim();
    }

    public void setSonuc(String sonuc) {
        if (sonuc == null || sonuc.isBlank()) {
            throw new IllegalArgumentException(
                    "Ekspertiz sonucu boş olamaz."
            );
        }

        this.sonuc = sonuc.trim();
    }

    @Override
    public String toString() {
        return "Ekspertiz ID: " + kayitId
                + ", Araç ID: " + aracId
                + ", Tarih: " + TarihAraci.formatla(tarih)
                + ", Uzman: " + uzmanAdi
                + ", Sonuç: " + sonuc;
    }


}
