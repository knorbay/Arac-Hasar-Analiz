package tr.bmt209.app;

import tr.bmt209.model.Ekspertiz;
import tr.bmt209.service.EkspertizServisi;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.exception.KayitBulunamadiException;
import tr.bmt209.util.GirisAraci;

import java.util.Scanner;
import java.util.List;
import java.time.LocalDate;

// Konsoldaki ekspertiz işlemlerini yönetir.
public class EkspertizMenusu {

    private final GirisAraci giris;
    private final EkspertizServisi servis = new EkspertizServisi();
    private final KayitMerkezi merkez = KayitMerkezi.getInstance();

    // Ekspertiz menüsünün giriş aracını başlatır.
    public EkspertizMenusu(Scanner scanner) {
        this.giris = new GirisAraci(scanner);
    }

    // Ekspertiz menüsündeki kullanıcı seçimlerini yönetir.
    public void ekspertizIslemleri() {

        System.out.println("1. Ekspertiz oluştur / güncelle");
        System.out.println("2. Ekspertizleri listele");
        System.out.println("0. Geri dön");

        int secim = giris.tamSayiOku("Seçiminiz: ", 0, 2);

        try {
            switch (secim) {
                case 1 -> ekspertizEkleGuncelle();
                case 2 -> ekspertizListele();
                case 0 -> {
                    return;
                }
            }

        } catch (KayitBulunamadiException | IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // Aynı ID varsa günceller, yoksa yeni kayıt oluşturur.
    private void ekspertizEkleGuncelle()
            throws KayitBulunamadiException {

        long kayitId = giris.idOku("Ekspertiz kayıt ID: ");

        Ekspertiz eski = merkez.ekspertizAra(kayitId);

        long aracId;

        if (eski != null) {
            System.out.println("Mevcut ekspertiz kaydı:");
            System.out.println(eski);

            if (!giris.evetMi("Güncellensin mi? (E/H): ")) {
                return;
            }

            aracId = eski.getAracId();

        } else {
            aracId = giris.idOku("Araç ID: ");

            if (!merkez.aracVarMi(aracId)) {
                throw new KayitBulunamadiException(
                        "Araç bulunamadı."
                );
            }
        }

        LocalDate tarih = giris.tarihOku(
                "Ekspertiz tarihi (GG.AA.YYYY): "
        );

        String uzman = giris.metinOku("Uzman adı: ");
        String sonuc = giris.metinOku("Ekspertiz sonucu: ");

        Ekspertiz ekspertiz = new Ekspertiz(
                kayitId, aracId, tarih, uzman, sonuc
        );

        if (eski == null) {
            servis.ekspertizEkle(ekspertiz);
            System.out.println("Ekspertiz kaydedildi.");

        } else {
            servis.ekspertizGuncelle(ekspertiz);
            System.out.println("Ekspertiz güncellendi.");
        }
    }

    // Kayıtları tarih sırasına göre gösterir.
    private void ekspertizListele() {

        List<Ekspertiz> kayitlar =
                servis.ekspertizleriListele();

        if (kayitlar.isEmpty()) {
            System.out.println("Ekspertiz kaydı bulunamadı.");
            return;
        }

        for (Ekspertiz ekspertiz : kayitlar) {
            System.out.println(ekspertiz);
            System.out.println("------------------------");
        }

        System.out.println("Toplam ekspertiz: " + kayitlar.size());
    }
}
