package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;

// Boya işlemlerine ait hasar kayıtlarını temsil eder.
public class BoyaHasari extends KaportaHasari {

    // Boya hasarının ortak alanları
    public BoyaHasari(
            long kayitId,
            long aracId,
            String parca,
            ParcaDurumu durum,
            LocalDate tarih,
            BigDecimal boyaMalzemeTutari,
            BigDecimal iscilikSaati,
            BigDecimal saatlikIscilikUcreti) {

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
    }

    // Hasarın boya türünde olduğunu belirtir.
    @Override
    public HasarTuru tur() {
        return HasarTuru.BOYA;
    }

    // Boya işlemi için bilgilendirme notu oluşturur.
    @Override
    public String riskNotu() {
        return getParca() + " parçasında boya işlemi mevcut.";
    }

    // Boya hasarının maliyet bilgilerini görüntüler.
    @Override
    public String toString() {
        return super.toString()
                + " | Toplam: " + toplamMaliyet() + " TL";
    }
}
