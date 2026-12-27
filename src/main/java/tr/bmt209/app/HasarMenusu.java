package tr.bmt209.app;

import tr.bmt209.model.hasar.*;
import tr.bmt209.service.HasarServisi;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.util.GirisAraci;
import tr.bmt209.exception.KayitBulunamadiException;

import java.util.Scanner;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

// Hasar kayıt işlemlerini yönetir.
public class HasarMenusu {

    private final GirisAraci giris;
    private final HasarServisi servis = new HasarServisi();
    private final KayitMerkezi merkez = KayitMerkezi.getInstance();

    // Hasar menüsünün giriş aracını başlatır.
    public HasarMenusu(Scanner scanner) {
        this.giris = new GirisAraci(scanner);
    }

    // Hasar menüsünü ve kullanıcı seçimlerini yönetir.
    public void hasarIslemleri() {
        System.out.println("1. Yeni hasar kaydı");
        System.out.println("2. Hasar geçmişini görüntüle");
        System.out.println("0. Geri dön");

        int secim = giris.tamSayiOku("Seçiminiz: ", 0, 2);

        try {
            switch (secim) {
                case 1 -> hasarEkle();
                case 2 -> gecmisGoster();
                case 0 -> {
                    return;
                }
            }

        } catch (KayitBulunamadiException e) {
            System.out.println(e.getMessage());

        } catch (IllegalArgumentException e) {
            System.out.println("Hatalı giriş: " + e.getMessage());
        }
    }

    // Kullanıcıdan hasar bilgilerini alır.
    private void hasarEkle()
            throws KayitBulunamadiException {

        long aracId = giris.idOku("Araç ID: ");

        if (!merkez.aracVarMi(aracId)) {
            throw new KayitBulunamadiException(
                    "Araç bulunamadı."
            );
        }

        long kayitId = giris.idOku("Hasar kayıt ID: ");

        if (merkez.hasarVarMi(kayitId)) {
            throw new IllegalArgumentException(
                    "Bu hasar ID'si zaten kayıtlı."
            );
        }

        String parca = giris.metinOku("Parça adı: ");

        LocalDate tarih = giris.tarihOku(
                "Hasar tarihi (GG.AA.YYYY): "
        );

        System.out.println("1. Boya");
        System.out.println("2. Parça değişimi");
        System.out.println("3. Mekanik hasar");
        System.out.println("4. Yapısal hasar");

        int tur = giris.tamSayiOku("Hasar türü: ", 1, 4);

        BigDecimal saat = giris.ondalikOku("İşçilik saati: ");
        BigDecimal ucret = giris.ondalikOku("Saatlik ücret: ");

        Hasar hasar = switch (tur) {
            case 1 -> new BoyaHasari(
                    kayitId, aracId, parca,
                    ParcaDurumu.BOYALI, tarih,
                    giris.ondalikOku("Boya bedeli: "),
                    saat, ucret
            );

            case 2 -> new ParcaDegisimi(
                    kayitId, aracId, parca,
                    ParcaDurumu.DEGISEN, tarih,
                    giris.ondalikOku("Boya bedeli: "),
                    saat, ucret,
                    giris.ondalikOku("Yeni parça bedeli: ")
            );

            case 3 -> new MekanikHasar(
                    kayitId, aracId, parca,
                    ParcaDurumu.HASARLI, tarih,
                    giris.ondalikOku("Parça bedeli: "),
                    giris.ondalikOku("Sarf malzeme bedeli: "),
                    saat, ucret
            );

            case 4 -> new YapisalHasar(
                    kayitId, aracId, parca,
                    ParcaDurumu.HASARLI, tarih,
                    giris.ondalikOku("Onarım malzeme bedeli: "),
                    giris.ondalikOku("Ölçüm bedeli: "),
                    saat, ucret,
                    giris.evetMi("Şasi hasarı var mı? (E/H): ")
            );

            default -> throw new IllegalArgumentException(
                    "Geçersiz hasar türü."
            );
        };

        hasar.setOdendi(
                giris.evetMi("Onarım masrafı ödendi mi? (E/H): ")
        );

        servis.hasarEkle(hasar);

        System.out.println("Hasar kaydedildi.");
        System.out.println(
                "Toplam maliyet: " + hasar.toplamMaliyet() + " TL"
        );
    }

    // Araca ait eski ve yeni hasarları gösterir.
    private void gecmisGoster()
            throws KayitBulunamadiException {

        long aracId = giris.idOku("Araç ID: ");

        List<Hasar> gecmis = servis.hasarGecmisi(aracId);

        if (gecmis.isEmpty()) {
            System.out.println("Hasar kaydı bulunamadı.");
            return;
        }

        for (Hasar hasar : gecmis) {
            System.out.println(hasar);

            System.out.println(
                    "Ödeme durumu: "
                            + (hasar.isOdendi()
                            ? "Ödendi" : "Ödenmedi")
            );

            System.out.println("------------------------");
        }

        System.out.println("Toplam kayıt: " + gecmis.size());
    }


    // Hasar türüne göre parçaları gösterir ve durumlarını günceller.
    public void parcaIslemleri() {
        try {
            long aracId = giris.idOku("Araç ID: ");

            List<Hasar> gecmis = servis.hasarGecmisi(aracId);

            if (gecmis.isEmpty()) {
                System.out.println("Hasar kaydı bulunamadı.");
                return;
            }

            HasarTuru[] turler = HasarTuru.values();

            for (int i = 0; i < turler.length; i++) {
                System.out.println((i + 1) + ". " + turler[i]);
            }

            int turSecimi = giris.tamSayiOku(
                    "Hasar türü: ", 1, turler.length
            );

            HasarTuru secilenTur = turler[turSecimi - 1];

            boolean bulundu = false;

            for (Hasar hasar : gecmis) {
                if (hasar.tur() != secilenTur) {
                    continue;
                }

                System.out.println(
                        "Kayıt ID: " + hasar.getKayitId()
                                + " | Parça: " + hasar.getParca()
                                + " | Durum: " + hasar.getDurum()
                );

                bulundu = true;
            }

            if (!bulundu) {
                System.out.println("Bu türde hasar bulunamadı.");
                return;
            }

            if (!giris.evetMi("Parça durumu güncellensin mi? (E/H): ")) {
                return;
            }

            long kayitId = giris.idOku("Hasar kayıt ID: ");
            Hasar hasar = servis.hasarAra(kayitId);

            if (hasar.getAracId() != aracId
                    || hasar.tur() != secilenTur) {
                throw new IllegalArgumentException(
                        "Seçilen hasar kaydı uygun değil."
                );
            }

            ParcaDurumu[] durumlar = ParcaDurumu.values();

            for (int i = 0; i < durumlar.length; i++) {
                System.out.println((i + 1) + ". " + durumlar[i]);
            }

            int durumSecimi = giris.tamSayiOku(
                    "Yeni parça durumu: ", 1, durumlar.length
            );
            synchronized (merkez) {
                hasar.setDurum(durumlar[durumSecimi - 1]);

                servis.hasarGuncelle(hasar);
            }
            System.out.println("Parça durumu güncellendi.");

        } catch (KayitBulunamadiException | IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }


    // Ödenmiş ve ödenmemiş onarım giderlerini ayrı ayrı gösterir.
    public void maliyetGoster() {
        try {
            long aracId = giris.idOku("Araç ID: ");

            List<Hasar> gecmis = servis.hasarGecmisi(aracId);

            // Satırlar ödeme durumunu, sütunlar gider türünü tutar.
            BigDecimal[][] giderler = {
                    {BigDecimal.ZERO, BigDecimal.ZERO},
                    {BigDecimal.ZERO, BigDecimal.ZERO}
            };

            for (Hasar hasar : gecmis) {

                int satir = hasar.isOdendi() ? 1 : 0;

                giderler[satir][0] = giderler[satir][0]
                        .add(hasar.parcaTutari());

                giderler[satir][1] = giderler[satir][1]
                        .add(hasar.iscilikTutari());
            }

            String[] basliklar = {
                    "Güncel giderler",
                    "Ödenmiş eski giderler"
            };

            String[] giderTurleri = {
                    "Parça ve malzeme",
                    "İşçilik"
            };

            System.out.println("===== ONARIM MALİYETLERİ =====");

            for (int i = 0; i < giderler.length; i++) {

                System.out.println(basliklar[i]);

                for (int j = 0; j < giderler[i].length; j++) {

                    System.out.println(
                            giderTurleri[j] + ": "
                                    + giderler[i][j] + " TL"
                    );
                }

                System.out.println("------------------------");
            }

            System.out.println(
                    "Güncel toplam maliyet: "
                            + servis.guncelMaliyet(aracId) + " TL"
            );

        } catch (KayitBulunamadiException e) {
            System.out.println(e.getMessage());
        }
    }

}
