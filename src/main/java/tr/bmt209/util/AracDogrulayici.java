package tr.bmt209.util;

import tr.bmt209.exception.GecersizAracException;
import tr.bmt209.model.*;
import java.time.Year;
import java.util.Set;
//Araçların bilgilerinin kurallara göre doğru olup olmadığını kontrol eder
//Geçersiz değerlerin kayıtlara eklenmesini önler
public final class AracDogrulayici {
    private static final Set<String> YAKIT_TIPLERI ;
    //Geçerli yakıt tiplerini sınıf yüklenirken hazırlar
    static {YAKIT_TIPLERI=Set.of("Benzin", "Dizel", "LPG");}

    private AracDogrulayici() {
    }

    public static void dogrula(Arac arac) {
        if (arac == null) {
            throw new GecersizAracException("Araç boş olamaz.");
        }
        if (arac.getAracId() <= 0) {
            throw new GecersizAracException("Araç ID pozitif olmalıdır");
        }
        if (arac.getMarka() == null || arac.getMarka().isBlank()) {
            throw new GecersizAracException("Marka boş olamaz");
        }
        if (arac.getModel() == null || arac.getModel().isBlank()) {
            throw new GecersizAracException("Model boş olamaz.");
        }
        if (arac.getModelYili() < 1886 || arac.getModelYili() > Year.now().getValue()) {
            throw new GecersizAracException("Geçersiz model yılı.");
        }
        if (arac.getKilometre() < 0) {
            throw new GecersizAracException("Kilometre 0'dan küçük olamaz.");
        }
        if (arac.getPiyasaDegeri() == null || arac.getPiyasaDegeri().signum() <= 0) {
            throw new GecersizAracException("Piyasa değeri 0 veya 0'dan küçük olamaz");
        }
        if (arac instanceof Otomobil otomobil) {
            otomobilDogrula(otomobil);
        }
        if (arac instanceof IctenYanmaliOtomobil otomobil) {
            ictenYanmaliDogrula(otomobil);
        } else if (arac instanceof ElektrikliOtomobil otomobil) {
            elektrikliDogrula(otomobil);
        } else if (arac instanceof SuvAraziAraci suv) {
            suvAraziDogrula(suv);
        }
    }
    private static void otomobilDogrula(Otomobil otomobil) {
        if (otomobil.getKapiSayisi() <= 0 || otomobil.getKoltukSayisi() <= 0) {
            throw new GecersizAracException("Kapı veya koltuk sayısı en az 1 olmalıdır");
        }
        if (otomobil.getKasaTipi() == null || otomobil.getKasaTipi().isBlank()) {
            throw new GecersizAracException("Kasa tipi boş olamaz");
        }
    }

    private static void ictenYanmaliDogrula(IctenYanmaliOtomobil otomobil) {
        if (otomobil.getMotorGucu() <= 0 || otomobil.getMotorHacmi() <= 0) {
            throw new GecersizAracException("Motor gücü ve motor hacmi pozitif bir sayı olmalıdır.");
        }
        pozitifDegerKontrol(otomobil.getYakitTuketimi(), "Yakıt tüketimi");
        pozitifDegerKontrol(otomobil.getDepoKapasitesi(), "Depo kapasitesi");
        yakitKontrol(otomobil.getYakitTipi());
    }

    private static void elektrikliDogrula(ElektrikliOtomobil otomobil) {
        pozitifDegerKontrol(otomobil.getBataryaKapasitesi(), "Batarya kapasitesi");
        pozitifDegerKontrol(otomobil.getEnerjiTuketimi(), "Enerji tüketimi");
        double saglik = otomobil.getBataryaSagligi();
        if (!Double.isFinite(saglik) || saglik < 0 || saglik > 100) {
            throw new GecersizAracException("Batarya sağlığı 0-100 arasında olmalıdır");
        }

    }

    private static void suvAraziDogrula(SuvAraziAraci suv) {
        pozitifDegerKontrol(suv.getYerdenYukseklik(), "Yerden yukseklik");
        pozitifDegerKontrol(suv.getBagajHacmi(), "Bagaj hacmi");
        if (!"Elektrik".equals(suv.getYakitTipi())) {
            yakitKontrol(suv.getYakitTipi());
        }
    }

    private static void yakitKontrol(String yakitTipi) {
        if (yakitTipi == null || !YAKIT_TIPLERI.contains(yakitTipi)){
            throw new GecersizAracException("Geçersiz yakıt tipi.");
        }
    }

    private static void pozitifDegerKontrol(double deger, String alan) {
        if (!Double.isFinite(deger) || deger <= 0) {
            throw new GecersizAracException(alan + " pozitif ve sonlu olmalıdır");
        }
    }
}