package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;

// Mekanik sistemlerdeki hasar ve onarım maliyetlerini temsil eder.
public class MekanikHasar extends Hasar {

    private BigDecimal parcaBedeli;
    private BigDecimal sarfMalzemeTutari;
    private BigDecimal iscilikSaati;
    private BigDecimal saatlikIscilikUcreti;

    // Mekanik hasarın ortak ve özel alanları
    public MekanikHasar(
            long kayitId,
            long aracId,
            String parca,
            ParcaDurumu durum,
            LocalDate tarih,
            BigDecimal parcaBedeli,
            BigDecimal sarfMalzemeTutari,
            BigDecimal iscilikSaati,
            BigDecimal saatlikIscilikUcreti) {

        super(kayitId, aracId, parca, durum, tarih);

        setParcaBedeli(parcaBedeli);
        setSarfMalzemeTutari(sarfMalzemeTutari);
        setIscilikSaati(iscilikSaati);
        setSaatlikIscilikUcreti(saatlikIscilikUcreti);
    }

    //get ve set metotları
    public BigDecimal getParcaBedeli() {
        return parcaBedeli;
    }

    public final void setParcaBedeli(BigDecimal parcaBedeli) {
        negatifOlamaz(parcaBedeli, "Parça bedeli");
        this.parcaBedeli = parcaBedeli;
    }

    public BigDecimal getSarfMalzemeTutari() {
        return sarfMalzemeTutari;
    }

    public final void setSarfMalzemeTutari(
            BigDecimal sarfMalzemeTutari) {

        negatifOlamaz(sarfMalzemeTutari, "Sarf malzemesi");
        this.sarfMalzemeTutari = sarfMalzemeTutari;
    }

    public BigDecimal getIscilikSaati() {
        return iscilikSaati;
    }

    public final void setIscilikSaati(BigDecimal iscilikSaati) {
        negatifOlamaz(iscilikSaati, "İşçilik saati");
        this.iscilikSaati = iscilikSaati;
    }

    public BigDecimal getSaatlikIscilikUcreti() {
        return saatlikIscilikUcreti;
    }

    public final void setSaatlikIscilikUcreti(
            BigDecimal saatlikIscilikUcreti) {

        negatifOlamaz(saatlikIscilikUcreti, "Saatlik ücret");
        this.saatlikIscilikUcreti = saatlikIscilikUcreti;
    }

    // Hasarın mekanik türde olduğunu belirtir.
    @Override
    public HasarTuru tur() {
        return HasarTuru.MEKANIK;
    }

    // Parça ve sarf malzemesi giderlerini toplar.
    @Override
    public BigDecimal parcaTutari() {
        return parcaBedeli.add(sarfMalzemeTutari);
    }

    // Toplam işçilik ücretini hesaplar.
    @Override
    public BigDecimal iscilikTutari() {
        return iscilikSaati.multiply(saatlikIscilikUcreti);
    }

    // Mekanik hasar hakkında risk notu oluşturur.
    @Override
    public String riskNotu() {
        return getParca()
                + " mekanik kontrol gerektirebilir.";
    }

    // Mekanik hasarın ayrıntılı bilgilerini görüntüler.
    @Override
    public String toString() {
        return super.toString()
                + " | Parça: " + parcaBedeli + " TL"
                + " | Sarf: " + sarfMalzemeTutari + " TL"
                + " | İşçilik: " + iscilikTutari() + " TL"
                + " | Toplam: " + toplamMaliyet() + " TL";
    }
}
