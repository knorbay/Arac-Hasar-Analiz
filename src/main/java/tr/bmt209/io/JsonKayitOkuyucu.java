package tr.bmt209.io;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import tr.bmt209.model.*;
import tr.bmt209.model.hasar.*;

import java.math.BigDecimal;
import java.time.LocalDate;

// JSON verilerinden doğrulanmış model nesneleri oluşturur.
final class JsonKayitOkuyucu {

    // Yardımcı sınıfın örneklenmesini engeller.
    private JsonKayitOkuyucu() {
    }

    // Araçları kendi alt sınıflarından oluşturur.
    static Arac aracOku(JsonObject j) {

        long id = id(j, "aracId");
        String marka = metin(j, "marka");
        String model = metin(j, "model");
        int yil = tamSayi(j, "modelYili");
        int km = tamSayi(j, "kilometre");
        BigDecimal fiyat = para(j, "piyasaDegeri");

        return switch (metin(j, "altTur")) {

            case "SuvAraziAraci" -> new SuvAraziAraci(
                    id, marka, model, yil, km, fiyat,
                    mantik(j, "dortCeker"),
                    ondalik(j, "yerdenYukseklik"),
                    ondalik(j, "bagajHacmi"),
                    metin(j, "yakitTipi")
            );

            case "IctenYanmaliOtomobil" ->
                    new IctenYanmaliOtomobil(
                            id, marka, model, yil, km, fiyat,
                            tamSayi(j, "kapiSayisi"),
                            tamSayi(j, "koltukSayisi"),
                            metin(j, "kasaTipi"),
                            mantik(j, "otomatikVites"),
                            tamSayi(j, "motorHacmi"),
                            tamSayi(j, "motorGucu"),
                            ondalik(j, "yakitTuketimi"),
                            ondalik(j, "depoKapasitesi"),
                            metin(j, "yakitTipi")
                    );

            case "ElektrikliOtomobil" ->
                    new ElektrikliOtomobil(
                            id, marka, model, yil, km, fiyat,
                            tamSayi(j, "kapiSayisi"),
                            tamSayi(j, "koltukSayisi"),
                            metin(j, "kasaTipi"),
                            mantik(j, "otomatikVites"),
                            ondalik(j, "bataryaKapasitesi"),
                            ondalik(j, "bataryaSagligi"),
                            ondalik(j, "enerjiTuketimi"),
                            mantik(j, "hizliSarjDestegi")
                    );

            default -> throw new IllegalArgumentException(
                    "Bilinmeyen araç alt türü."
            );
        };
    }

    // Hasarları maliyet ve ödeme bilgileriyle oluşturur.
    static Hasar hasarOku(JsonObject j) {

        long kayitId = id(j, "kayitId");
        long aracId = id(j, "aracId");

        String parca = metin(j, "parca");
        LocalDate tarih = LocalDate.parse(metin(j, "tarih"));

        ParcaDurumu durum = ParcaDurumu.valueOf(
                metin(j, "durum")
        );

        BigDecimal saat = para(j, "iscilikSaati");
        BigDecimal ucret = para(j, "saatlikIscilikUcreti");

        Hasar hasar = switch (metin(j, "altTur")) {

            case "BoyaHasari" -> new BoyaHasari(
                    kayitId, aracId, parca, durum, tarih,
                    para(j, "boyaMalzemeTutari"),
                    saat, ucret
            );

            case "ParcaDegisimi" -> new ParcaDegisimi(
                    kayitId, aracId, parca, durum, tarih,
                    para(j, "boyaMalzemeTutari"),
                    saat, ucret,
                    para(j, "yeniParcaBedeli")
            );

            case "MekanikHasar" -> new MekanikHasar(
                    kayitId, aracId, parca, durum, tarih,
                    para(j, "parcaBedeli"),
                    para(j, "sarfMalzemeTutari"),
                    saat, ucret
            );

            case "YapisalHasar" -> new YapisalHasar(
                    kayitId, aracId, parca, durum, tarih,
                    para(j, "onarimMalzemeTutari"),
                    para(j, "olcumTutari"),
                    saat, ucret,
                    mantik(j, "sasiHasari")
            );

            default -> throw new IllegalArgumentException(
                    "Bilinmeyen hasar alt türü."
            );
        };

        hasar.setOdendi(mantik(j, "odendi"));

        return hasar;
    }

    // JSON verilerinden ekspertiz kaydını oluşturur.
    static Ekspertiz ekspertizOku(JsonObject j) {

        return new Ekspertiz(
                id(j, "kayitId"),
                id(j, "aracId"),
                LocalDate.parse(metin(j, "tarih")),
                metin(j, "uzmanAdi"),
                metin(j, "sonuc")
        );
    }

    // Zorunlu JSON alanlarını kontrol eder.
    private static JsonPrimitive alan(
            JsonObject j, String ad) {

        if (!j.has(ad) || !j.get(ad).isJsonPrimitive()) {
            throw new IllegalArgumentException(
                    "Eksik veya geçersiz alan: " + ad
            );
        }

        return j.getAsJsonPrimitive(ad);
    }

    // JSON alanındaki metin değerini doğrular ve döndürür.
    private static String metin(JsonObject j, String ad) {
        JsonPrimitive deger = alan(j, ad);

        if (!deger.isString()) {
            throw new IllegalArgumentException(
                    "Metin bekleniyor: " + ad
            );
        }

        return deger.getAsString();
    }

    // Sayısal JSON değerini BigDecimal olarak döndürür.
    private static BigDecimal para(JsonObject j, String ad) {
        JsonPrimitive deger = alan(j, ad);

        if (!deger.isNumber()) {
            throw new IllegalArgumentException(
                    "Sayı bekleniyor: " + ad
            );
        }

        return deger.getAsBigDecimal();
    }

    // Kimlik değerini kayıpsız biçimde long türüne dönüştürür.
    private static long id(JsonObject j, String ad) {
        return para(j, ad).longValueExact();
    }

    // Sayısal değeri kayıpsız biçimde int türüne dönüştürür.
    private static int tamSayi(JsonObject j, String ad) {
        return para(j, ad).intValueExact();
    }

    // Sayısal değeri double türüne dönüştürür.
    private static double ondalik(JsonObject j, String ad) {
        return para(j, ad).doubleValue();
    }

    // JSON alanındaki boolean değeri doğrular ve döndürür.
    private static boolean mantik(JsonObject j, String ad) {
        JsonPrimitive deger = alan(j, ad);

        if (!deger.isBoolean()) {
            throw new IllegalArgumentException(
                    "Boolean bekleniyor: " + ad
            );
        }

        return deger.getAsBoolean();
    }
}
