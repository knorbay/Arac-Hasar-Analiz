package tr.bmt209.app;

import tr.bmt209.model.Arac;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.service.AnalizRaporu;
import tr.bmt209.service.HasarServisi;
import tr.bmt209.service.Raporlanabilir;
import tr.bmt209.util.GirisAraci;
import tr.bmt209.exception.KayitBulunamadiException;

import java.util.Scanner;
import java.nio.file.Path;
import java.io.IOException;

// Konsoldaki rapor işlemlerini yönetir.
public class RaporMenusu {

    private final GirisAraci giris;

    private final KayitMerkezi merkez =
            KayitMerkezi.getInstance();

    private final HasarServisi hasarServisi =
            new HasarServisi();

    public RaporMenusu(Scanner scanner) {
        this.giris = new GirisAraci(scanner);
    }

    public void raporIslemleri() {

        System.out.println("1. Rapor oluştur ve görüntüle");
        System.out.println("2. Rapor oluştur ve kaydet");
        System.out.println("3. Kayıtlı raporu aç");
        System.out.println("0. Geri dön");

        int secim = giris.tamSayiOku(
                "Seçiminiz: ", 0, 3
        );

        try {
            switch (secim) {
                case 1 -> raporGoster();
                case 2 -> raporKaydet();
                case 3 -> kayitliRaporAc();
                case 0 -> {
                    return;
                }
            }

        } catch (KayitBulunamadiException e) {
            System.out.println(e.getMessage());

        } catch (IOException e) {
            System.out.println(
                    "Dosya işleminde hata: " + e.getMessage()
            );

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // Seçilen araca ait raporu hazırlar.
    private AnalizRaporu raporHazirla(long aracId)
            throws KayitBulunamadiException {

        Arac arac = merkez.aracAra(aracId);

        if (arac == null) {
            throw new KayitBulunamadiException(
                    "Araç bulunamadı."
            );
        }

        return new AnalizRaporu(
                arac,
                hasarServisi.hasarGecmisi(aracId),
                merkez.ekspertizleriListele()
        );
    }

    private void raporGoster()
            throws KayitBulunamadiException {

        long aracId = giris.idOku("Araç ID: ");

        AnalizRaporu rapor = raporHazirla(aracId);

        boolean detayli = giris.evetMi(
                "Detaylı rapor gösterilsin mi? (E/H): "
        );

        System.out.println(
                rapor.raporOlustur(detayli)
        );
    }

    private void raporKaydet()
            throws KayitBulunamadiException, IOException {

        long aracId = giris.idOku("Araç ID: ");

        Raporlanabilir rapor = raporHazirla(aracId);

        Path hedef = raporYolu(aracId);

        rapor.kaydet(hedef);

        System.out.println(
                "Rapor kaydedildi: " + hedef.toAbsolutePath()
        );
    }

    private void kayitliRaporAc() throws IOException {

        long aracId = giris.idOku("Araç ID: ");

        String metin = AnalizRaporu.raporOku(
                raporYolu(aracId)
        );

        System.out.println(metin);
    }

    private Path raporYolu(long aracId) {
        return Path.of(
                "reports", "rapor-" + aracId + ".txt"
        );
    }
}
