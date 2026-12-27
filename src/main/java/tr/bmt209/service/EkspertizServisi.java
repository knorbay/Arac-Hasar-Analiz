package tr.bmt209.service;

import tr.bmt209.model.Ekspertiz;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.exception.KayitBulunamadiException;

import java.util.List;
import java.util.Comparator;

// Araçlara ait ekspertiz kayıtlarının yönetimini sağlar.
public class EkspertizServisi {

    private final KayitMerkezi merkez =
            KayitMerkezi.getInstance();

    public void ekspertizEkle(Ekspertiz ekspertiz)
            throws KayitBulunamadiException {

        merkez.ekspertizEkle(ekspertiz);
    }

    // Bulunamayan ekspertiz kayıtları için checked exception fırlatır.
    public Ekspertiz ekspertizAra(long kayitId)
            throws KayitBulunamadiException {

        Ekspertiz ekspertiz = merkez.ekspertizAra(kayitId);

        if (ekspertiz == null) {
            throw new KayitBulunamadiException(
                    "Ekspertiz kaydı bulunamadı: " + kayitId
            );
        }

        return ekspertiz;
    }

    public void ekspertizGuncelle(Ekspertiz ekspertiz)
            throws KayitBulunamadiException {

        merkez.ekspertizGuncelle(ekspertiz);
    }

    public boolean ekspertizSil(long kayitId) {
        return merkez.ekspertizSil(kayitId);
    }

    // Ekspertizleri yeniden eskiye sıralar.
    public List<Ekspertiz> ekspertizleriListele() {
        List<Ekspertiz> liste =
                merkez.ekspertizleriListele();

        liste.sort(
                Comparator.comparing(Ekspertiz::getTarih)
                        .reversed()
        );

        return liste;
    }
}
