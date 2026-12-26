package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;

// Hasarlı parçanın değiştirilmesine ait maliyetleri temsil eder.
public class ParcaDegisimi extends KaportaHasari {

    private BigDecimal yeniParcaBedeli;

    // Parça değişiminin ortak ve özel alanları
    public ParcaDegisimi(
            long kayitId,
            long aracId,
            String parca,
            ParcaDurumu durum,
            LocalDate tarih,
            BigDecimal boyaMalzemeTutari,
            BigDecimal iscilikSaati,
            BigDecimal saatlikIscilikUcreti,
            BigDecimal yeniParcaBedeli) {

        super(
                kayitId,
                aracId,
                parca,
                durum,
                tarih,
                boyaMalzemeTutari,
                iscilikSaati,
                saatlikIscilikUcreti
        );

        setYeniParcaBedeli(yeniParcaBedeli);
    }

    public BigDecimal getYeniParcaBedeli() {
        return yeniParcaBedeli;
    }

    // Yeni parça bedelinin geçerliliğini kontrol eder.
    public final void setYeniParcaBedeli(
            BigDecimal yeniParcaBedeli) {

        negatifOlamaz(yeniParcaBedeli, "Parça bedeli");

        this.yeniParcaBedeli = yeniParcaBedeli;
    }

    // Hasarın parça değişimi türünde olduğunu belirtir.
    @Override
    public HasarTuru tur() {
        return HasarTuru.DEGISIM;
    }

    // Boya giderine yeni parça bedelini ekler.
    @Override
    public BigDecimal parcaTutari() {
        return super.parcaTutari().add(yeniParcaBedeli);
    }

    // Değişim işlemi hakkında bilgilendirme notu oluşturur.
    @Override
    public String riskNotu() {
        return getParca()
                + " parçası için değişim işlemi kayıtlı.";
    }

    // Parça değişiminin maliyet bilgilerini görüntüler.
    @Override
    public String toString() {
        return super.toString()
                + " | Yeni parça: " + yeniParcaBedeli + " TL"
                + " | Toplam: " + toplamMaliyet() + " TL";
    }
}
