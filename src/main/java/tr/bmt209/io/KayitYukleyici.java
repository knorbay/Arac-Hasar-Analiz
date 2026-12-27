package tr.bmt209.io;

import tr.bmt209.model.Arac;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.hasar.Hasar;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.exception.KayitBulunamadiException;

import java.io.IOException;

// Program açılırken JSON kayıtlarını merkezi depoya aktarır.
public final class KayitYukleyici {

    // Yardımcı sınıfın örneklenmesini engeller.
    private KayitYukleyici() {
    }

    // JSON kayıtlarını ortak kilit altında merkezi depoya aktarır.
    public static void yukle(JsonDosya jsonDosya)
            throws IOException, KayitBulunamadiException {

        JsonDosya.Kayitlar kayitlar = jsonDosya.oku();

        KayitMerkezi merkez = KayitMerkezi.getInstance();

        synchronized (merkez) {

            for (Arac arac : kayitlar.araclar()) {
                merkez.aracEkle(arac);
            }

            for (Hasar hasar : kayitlar.hasarlar()) {
                merkez.hasarEkle(hasar);
            }

            for (Ekspertiz ekspertiz : kayitlar.ekspertizler()) {
                merkez.ekspertizEkle(ekspertiz);
            }
        }
    }
}
