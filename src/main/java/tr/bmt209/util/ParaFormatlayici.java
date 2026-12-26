package tr.bmt209.util;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class ParaFormatlayici {
    private ParaFormatlayici() {}
    public static String formatla(BigDecimal tutar) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("tr-TR")).format(tutar);
    }
}

