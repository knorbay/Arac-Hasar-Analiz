package tr.bmt209.model.hasar;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import tr.bmt209.service.MaliyetHesaplanabilir;
import tr.bmt209.exception.GecersizHasarException;

//Aracın kendisine bağımlı olmadan kimliği üzerinden tek bir hasar olayını temsil eder.
public abstract class Hasar implements MaliyetHesaplanabilir {

    private final long kayitId;
    private final long aracId;
    private String parca;
    private LocalDate tarih;
    private ParcaDurumu durum;
    private boolean odendi = false;

    //Yeni olay için bugünün tarihini kullanır.
    protected Hasar(long kayitId, long aracId,
                    String parca, ParcaDurumu durum) {

        this(kayitId, aracId, parca, durum, LocalDate.now());
    }

    //Tarihi bilinen olayı oluşturur.
    protected Hasar(long kayitId, long aracId,
                    String parca, ParcaDurumu durum,
                    LocalDate tarih) {

        if (kayitId <= 0 || aracId <= 0) {
            throw new IllegalArgumentException(
                    "Kimlikler pozitif olmalı."
            );
        }

        this.kayitId = kayitId;
        this.aracId = aracId;

        setParca(parca);
        setTarih(tarih);
        setDurum(durum);
    }

    //İşlem türünü alt sınıf belirler.
    public abstract HasarTuru tur();

    //Ekspertiz uyarısının gerekçesini belirler.
    public abstract String riskNotu();

    //get ve set metotları
    public long getKayitId() {
        return kayitId;
    }

    public long getAracId() {
        return aracId;
    }

    public String getParca() {
        return parca;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public ParcaDurumu getDurum() {
        return durum;
    }

    // Boş parça adlarını reddeder ve gereksiz boşlukları temizler.
    public final void setParca(String parca) {
        if (parca == null || parca.isBlank()) {
            throw new IllegalArgumentException(
                    "Parça gerekli."
            );
        }

        this.parca = parca.strip();
    }

    // Gelecekteki veya geçersiz hasar tarihlerini reddeder.
    public final void setTarih(LocalDate tarih) {
        if (tarih == null || tarih.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Tarih geçersiz."
            );
        }

        this.tarih = tarih;
    }

    // Parça durumunun null olmasını engeller.
    public final void setDurum(ParcaDurumu durum) {
        this.durum = Objects.requireNonNull(
                durum, "Durum gerekli."
        );
    }

    public boolean isOdendi() {
        return odendi;
    }

    // Onarım masrafının ödenme durumunu günceller.
    public void setOdendi(boolean odendi) {
        this.odendi = odendi;
    }

    //Parça, boya ve işçilik giderlerini toplar.
    @Override
    public BigDecimal toplamMaliyet() {
        return parcaTutari().add(iscilikTutari());
    }

    //Geçmiş listesi için kısa olay metni üretir.
    @Override
    public String toString() {
        return kayitId + " " + tarih + " "
                + parca + " " + tur();
    }


    // Maliyet ve işçilik değerlerinin geçerliliğini kontrol eder.
    protected static void negatifOlamaz(
            BigDecimal deger, String alan) {

        if (deger == null || deger.signum() < 0) {
            throw new GecersizHasarException(
                    alan + " boş veya negatif olamaz."
            );
        }
    }

}
