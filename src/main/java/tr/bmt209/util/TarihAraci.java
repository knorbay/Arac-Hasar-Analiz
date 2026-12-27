package tr.bmt209.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

// Ortak tarih işlemleri.
public final class TarihAraci {

    // 31 Şubat gibi takvimde bulunmayan tarihlerin kabul edilmesini engeller.
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private TarihAraci() {
    }

    // Tarihi okunabilir biçime dönüştürür.
    public static String formatla(LocalDate tarih) {
        return tarih.format(FORMAT);
    }

    // Kullanıcının girdiği metni tarihe dönüştürür.
    public static LocalDate tariheCevir(String metin) {
        return LocalDate.parse(metin.trim(), FORMAT);
    }

    public static boolean gelecekteMi(LocalDate tarih) {
        return tarih.isAfter(LocalDate.now());
    }

    public static boolean onceMi(LocalDate tarih1,
                                 LocalDate tarih2) {
        return tarih1.isBefore(tarih2);
    }

    public static LocalDate gunEkle(LocalDate tarih, long gun) {
        return tarih.plusDays(gun);
    }

    public static LocalDate gunCikar(LocalDate tarih, long gun) {
        return tarih.minusDays(gun);
    }

    // Tarihin bugün dahil son 30 takvim günü içinde olup olmadığını kontrol eder.
    public static boolean sonOtuzGunIcindeMi(
            LocalDate tarih, LocalDate bugun) {

        LocalDate baslangic = gunCikar(bugun, 29);

        LocalDate bitis = gunEkle(bugun, 1);

        return !tarih.isBefore(baslangic)
                && tarih.isBefore(bitis);
    }

}
