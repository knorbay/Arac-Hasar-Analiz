package tr.bmt209.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

// Ortak tarih işlemleri.
public final class TarihAraci {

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
}
