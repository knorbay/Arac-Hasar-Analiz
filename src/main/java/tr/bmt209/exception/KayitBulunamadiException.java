package tr.bmt209.exception;

// Aranan kayıt bulunamadığında fırlatılır.
public class KayitBulunamadiException extends Exception {

    public KayitBulunamadiException(String mesaj) {
        super(mesaj);
    }
}
