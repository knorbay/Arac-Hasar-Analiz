package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;

// Kaporta hasarlarının ortak maliyet bilgilerini içerir.
public abstract class KaportaHasari extends Hasar {

    private BigDecimal boyaMalzemeTutari;
    private BigDecimal iscilikSaati;
    private BigDecimal saatlikIscilikUcreti;

    // Kaporta hasarının ortak alanlarını başlatır.
    protected KaportaHasari(
            long kayitId,
            long aracId,
            String parca,
            ParcaDurumu durum,
            LocalDate tarih,
            BigDecimal boyaMalzemeTutari,
            BigDecimal iscilikSaati,
            BigDecimal saatlikIscilikUcreti) {

        super(kayitId, aracId, parca, durum, tarih);

        setBoyaMalzemeTutari(boyaMalzemeTutari);
        setIscilikSaati(iscilikSaati);
        setSaatlikIscilikUcreti(saatlikIscilikUcreti);
    }

    //get ve set metotları
    public BigDecimal getBoyaMalzemeTutari() {
        return boyaMalzemeTutari;
    }

    public final void setBoyaMalzemeTutari(
            BigDecimal boyaMalzemeTutari) {

        negatifOlamaz(boyaMalzemeTutari, "Boya tutarı");
        this.boyaMalzemeTutari = boyaMalzemeTutari;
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

    // Ortak boya malzemesi giderini hesaplar.
    @Override
    public BigDecimal parcaTutari() {
        return boyaMalzemeTutari;
    }

    // İşçilik süresi ile saatlik ücreti çarpar.
    @Override
    public BigDecimal iscilikTutari() {
        return iscilikSaati.multiply(saatlikIscilikUcreti);
    }

    // Üst sınıfın açıklamasına maliyet bilgilerini ekler.
    @Override
    public String toString() {
        return super.toString()
                + " | Boya: " + boyaMalzemeTutari + " TL"
                + " | İşçilik: " + iscilikTutari() + " TL";
    }

    @Override
    public abstract HasarTuru tur();

    @Override
    public abstract String riskNotu();


}
