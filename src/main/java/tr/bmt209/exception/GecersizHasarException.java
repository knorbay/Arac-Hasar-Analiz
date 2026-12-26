package tr.bmt209.exception;

// Geçersiz hasar ve maliyet girişlerini temsil eder.
public class GecersizHasarException
        extends IllegalArgumentException {

    // Hata mesajını üst sınıfa aktarır.
    public GecersizHasarException(String mesaj) {
        super(mesaj);
    }
}
