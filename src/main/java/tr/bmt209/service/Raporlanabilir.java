package tr.bmt209.service;

import java.io.IOException;
import java.nio.file.Path;

//Ekspertiz ve maliyet çıktılarının ortak sözleşmesi.
public interface Raporlanabilir {
    String ozet();
    String raporOlustur();

    void kaydet(Path hedef) throws IOException;
}