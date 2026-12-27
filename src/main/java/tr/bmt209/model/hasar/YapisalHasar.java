package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;

// Aracın taşıyıcı yapısındaki hasarları temsil eder.
public class YapisalHasar extends Hasar {

    private BigDecimal onarimMalzemeTutari;
    private BigDecimal olcumTutari;
    private BigDecimal iscilikSaati;
    private BigDecimal saatlikIscilikUcreti;
    private boolean sasiHasari;

    // Yapısal hasarın ortak ve özel alanları
    public YapisalHasar(
            long kayitId,
            long aracId,
            String parca,
            ParcaDurumu durum,
            LocalDate tarih,
            BigDecimal onarimMalzemeTutari,
            BigDecimal olcumTutari,
            BigDecimal iscilikSaati,
            BigDecimal saatlikIscilikUcreti,
            boolean sasiHasari) {

        super(kayitId, aracId, parca, durum, tarih);

        setOnarimMalzemeTutari(onarimMalzemeTutari);
        setOlcumTutari(olcumTutari);
        setIscilikSaati(iscilikSaati);
        setSaatlikIscilikUcreti(saatlikIscilikUcreti);
        setSasiHasari(sasiHasari);
    }

    //get ve set metotları
    public BigDecimal getOnarimMalzemeTutari() {
        return onarimMalzemeTutari;
    }

    public final void setOnarimMalzemeTutari(
            BigDecimal onarimMalzemeTutari) {

        negatifOlamaz(
                onarimMalzemeTutari,
                "Onarım malzemesi"
        );

        this.onarimMalzemeTutari = onarimMalzemeTutari;
    }

    public BigDecimal getOlcumTutari() {
        return olcumTutari;
    }

    public final void setOlcumTutari(
            BigDecimal olcumTutari) {

        negatifOlamaz(olcumTutari, "Ölçüm tutarı");
        this.olcumTutari = olcumTutari;
    }

    public BigDecimal getIscilikSaati() {
        return iscilikSaati;
    }

    public final void setIscilikSaati(
            BigDecimal iscilikSaati) {

        negatifOlamaz(iscilikSaati, "İşçilik saati");
        this.iscilikSaati = iscilikSaati;
    }

    public BigDecimal getSaatlikIscilikUcreti() {
        return saatlikIscilikUcreti;
    }

    public final void setSaatlikIscilikUcreti(
            BigDecimal saatlikIscilikUcreti) {

        negatifOlamaz(
                saatlikIscilikUcreti,
                "Saatlik ücret"
        );

        this.saatlikIscilikUcreti = saatlikIscilikUcreti;
    }

    // Şasi hasarı bulunup bulunmadığını döndürür.
    public boolean isSasiHasari() {
        return sasiHasari;
    }

    public final void setSasiHasari(boolean sasiHasari) {
        this.sasiHasari = sasiHasari;
    }


    // Hasarın yapısal türde olduğunu belirtir.
    @Override
    public HasarTuru tur() {
        return HasarTuru.YAPISAL;
    }

    // Onarım malzemelerinin giderini hesaplar.
    @Override
    public BigDecimal parcaTutari() {
        return onarimMalzemeTutari;
    }

    // Yapısal hasarlarda işçilik maliyetine ölçüm bedeli de dahil edilir.
    @Override
    public BigDecimal iscilikTutari() {
        return iscilikSaati
                .multiply(saatlikIscilikUcreti)
                .add(olcumTutari);
    }

    // Yapısal hasarın durumuna göre risk notu üretir.
    @Override
    public String riskNotu() {
        return sasiHasari
                ? "Yüksek risk: Şasi hasarı mevcut."
                : "Yapısal hasar: Uzman kontrolü gerekli.";
    }

    // Yapısal hasarın ayrıntılı bilgilerini görüntüler.
    @Override
    public String toString() {
        return super.toString()
                + " | Malzeme: " + onarimMalzemeTutari + " TL"
                + " | Ölçüm: " + olcumTutari + " TL"
                + " | İşçilik ve ölçüm: " + iscilikTutari() + " TL"
                + " | Toplam: " + toplamMaliyet() + " TL"
                + " | " + riskNotu();
    }
}
