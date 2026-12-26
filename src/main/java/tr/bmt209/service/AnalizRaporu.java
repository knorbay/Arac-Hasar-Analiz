package tr.bmt209.service;

import tr.bmt209.model.Arac;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.Degerlenebilir;
import tr.bmt209.model.hasar.Hasar;
import tr.bmt209.util.TarihAraci;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Comparator;
import java.util.Objects;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

// Aracın maliyet ve ekspertiz bilgilerini raporlar.
public final class AnalizRaporu
        implements Raporlanabilir, MaliyetHesaplanabilir {

    private final BigDecimal parcaMaliyeti;
    private final BigDecimal iscilikMaliyeti;
    private final String ozetMetni;
    private final String detayMetni;

    public AnalizRaporu(Arac arac,
                        List<Hasar> hasarlar,
                        List<Ekspertiz> ekspertizler) {

        Objects.requireNonNull(arac);

        List<Hasar> aracHasarlari = hasarlar.stream()
                .filter(h -> h.getAracId() == arac.getAracId())
                .sorted(Comparator.comparing(Hasar::getTarih)
                        .reversed())
                .toList();

        List<Ekspertiz> aracEkspertizleri = ekspertizler.stream()
                .filter(e -> e.getAracId() == arac.getAracId())
                .sorted(Comparator.comparing(Ekspertiz::getTarih)
                        .reversed())
                .toList();

        BigDecimal parca = BigDecimal.ZERO;
        BigDecimal iscilik = BigDecimal.ZERO;
        BigDecimal eskiMaliyet = BigDecimal.ZERO;

        for (Hasar hasar : aracHasarlari) {

            if (hasar.isOdendi()) {
                eskiMaliyet = eskiMaliyet.add(
                        hasar.toplamMaliyet()
                );
                continue;
            }

            parca = parca.add(hasar.parcaTutari());
            iscilik = iscilik.add(hasar.iscilikTutari());
        }

        this.parcaMaliyeti = parca;
        this.iscilikMaliyeti = iscilik;

        Degerlenebilir degerleme =
                new DegerlemeServisi(arac, aracHasarlari);

        StringBuilder ozet = new StringBuilder();

        ozet.append("===== ARAÇ ANALİZ RAPORU =====\n");
        ozet.append("Rapor tarihi: ")
                .append(TarihAraci.formatla(LocalDate.now()))
                .append("\n");

        ozet.append("Araç ID: ")
                .append(arac.getAracId()).append("\n");

        ozet.append("Araç: ")
                .append(arac.getMarka()).append(" ")
                .append(arac.getModel()).append("\n");

        ozet.append("Model yılı: ")
                .append(arac.getModelYili()).append("\n");

        ozet.append("Kilometre: ")
                .append(arac.getKilometre()).append("\n");

        ozet.append("Hasar sayısı: ")
                .append(aracHasarlari.size()).append("\n");

        ozet.append("Piyasa değeri: ")
                .append(tutar(degerleme.piyasaDegeri())).append("\n");

        ozet.append("Parça ve malzeme: ")
                .append(tutar(parcaTutari())).append("\n");

        ozet.append("İşçilik: ")
                .append(tutar(iscilikTutari())).append("\n");

        ozet.append("Güncel onarım maliyeti: ")
                .append(tutar(toplamMaliyet())).append("\n");

        ozet.append("Ödenmiş eski giderler: ")
                .append(tutar(eskiMaliyet)).append("\n");

        ozet.append("Tahmini değer kaybı: ")
                .append(tutar(degerleme.degerKaybi())).append("\n");

        ozet.append("Düzeltilmiş araç değeri: ")
                .append(tutar(degerleme.duzeltilmisDeger()))
                .append("\n");

        this.ozetMetni = ozet.toString();

        StringBuilder detay = new StringBuilder(ozetMetni);

        detay.append("\n===== HASAR GEÇMİŞİ =====\n");

        if (aracHasarlari.isEmpty()) {
            detay.append("Hasar kaydı bulunamadı.\n");
        }

        for (Hasar hasar : aracHasarlari) {

            detay.append("Kayıt ID: ")
                    .append(hasar.getKayitId()).append("\n");

            detay.append("Tarih: ")
                    .append(TarihAraci.formatla(hasar.getTarih()))
                    .append("\n");

            detay.append("Parça: ")
                    .append(hasar.getParca()).append("\n");

            detay.append("Hasar türü: ")
                    .append(hasar.tur()).append("\n");

            detay.append("Parça durumu: ")
                    .append(hasar.getDurum()).append("\n");

            detay.append("Maliyet: ")
                    .append(tutar(hasar.toplamMaliyet()))
                    .append("\n");

            detay.append("Ödeme durumu: ")
                    .append(hasar.isOdendi()
                            ? "Ödendi" : "Ödenmedi")
                    .append("\n");

            detay.append("Risk: ")
                    .append(hasar.riskNotu()).append("\n");

            detay.append("------------------------\n");
        }

        detay.append("\n===== EKSPERTİZ KAYITLARI =====\n");

        if (aracEkspertizleri.isEmpty()) {
            detay.append("Ekspertiz kaydı bulunamadı.\n");
        }

        for (Ekspertiz ekspertiz : aracEkspertizleri) {
            detay.append(ekspertiz).append("\n");
            detay.append("------------------------\n");
        }

        detay.append("\nDeğerleme sonuçları tahmin niteliğindedir.\n");

        this.detayMetni = detay.toString();
    }

    @Override
    public BigDecimal parcaTutari() {
        return parcaMaliyeti;
    }

    @Override
    public BigDecimal iscilikTutari() {
        return iscilikMaliyeti;
    }

    @Override
    public BigDecimal toplamMaliyet() {
        return parcaTutari().add(iscilikTutari());
    }

    @Override
    public String ozet() {
        return ozetMetni;
    }

    @Override
    public String raporOlustur() {
        return detayMetni;
    }

    // Kullanıcı özet veya detaylı rapor seçebilir.
    public String raporOlustur(boolean detayli) {
        return detayli ? raporOlustur() : ozet();
    }

    @Override
    public void kaydet(Path hedef) throws IOException {

        Path yol = hedef.toAbsolutePath().normalize();

        Files.createDirectories(yol.getParent());

        Files.writeString(
                yol,
                raporOlustur(),
                StandardCharsets.UTF_8
        );
    }

    private static String tutar(BigDecimal deger) {
        return deger.toPlainString() + " TL";
    }

    // Daha önce kaydedilen raporu dosyadan okur.
    public static String raporOku(Path kaynak)
            throws IOException {

        return Files.readString(
                kaynak, StandardCharsets.UTF_8
        );
    }
}
