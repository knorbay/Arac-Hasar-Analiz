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
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.Scanner;
import java.io.File;

// Aracın maliyet ve ekspertiz bilgilerini raporlar.
public final class AnalizRaporu
        implements Raporlanabilir, MaliyetHesaplanabilir {

    private final BigDecimal parcaMaliyeti;
    private final BigDecimal iscilikMaliyeti;
    private final String ozetMetni;
    private final String detayMetni;

    // Verilen araç için maliyet, değer kaybı, hasar geçmişi ve ekspertiz bilgilerini birleştirir.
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

            // Ödenmiş eski giderler raporda gösterilir ancak güncel onarım maliyetine eklenmez.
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

        ozet.append("\nDeğerleme sonuçları tahmin niteliğindedir.\n");

        // Son 30 takvim günündeki hasar kayıtlarını sayar.
        LocalDate bugun = LocalDate.now();

        long sonOtuzGunHasarSayisi = hasarlar.stream()
                .filter(h -> h.getAracId() == arac.getAracId())
                .filter(h -> TarihAraci.sonOtuzGunIcindeMi(
                        h.getTarih(), bugun
                ))
                .count();

        ozet.append("\nSon 30 takvim günündeki hasar sayısı: ")
                .append(sonOtuzGunHasarSayisi)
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

    // Varsayılan raporu TXT dosyasına kaydeder.
    @Override
    public void kaydet(Path hedef) throws IOException {

        kaydet(hedef, raporOlustur());
    }

    // Belirtilen rapor türünü TXT dosyasına kaydeder.
    public void kaydet(Path hedef, boolean detayli)
            throws IOException {

        kaydet(hedef, raporOlustur(detayli));
    }

    // Rapor metnini ortak dosya yazma mekanizmasıyla kaydeder.
    private void kaydet(Path hedef, String metin)
            throws IOException {

        Path ustKlasor = hedef.toAbsolutePath().getParent();

        if (ustKlasor != null) {
            Files.createDirectories(ustKlasor);
        }

        try (BufferedWriter yazici = new BufferedWriter(
                new FileWriter(
                        hedef.toFile(),
                        StandardCharsets.UTF_8
                )
        )) {
            yazici.write(metin);
        }
    }

    private static String tutar(BigDecimal deger) {
        return deger.toPlainString() + " TL";
    }

    // Path türündeki dosya yolundan rapor okur.
    public static String raporOku(Path kaynak)
            throws IOException {

        return raporOku(kaynak.toFile());
    }

    // File türündeki dosyadan rapor okur.
    public static String raporOku(File kaynak)
            throws IOException {

        StringBuilder metin = new StringBuilder();

        try (Scanner scanner = new Scanner(
                kaynak,
                StandardCharsets.UTF_8
        )) {

            // Rapor okunurken orijinal satır sonlarının korunmasını sağlar.
            scanner.useDelimiter("(?<=\\n)");

            while (scanner.hasNext()) {
                metin.append(scanner.next());
            }

            if (scanner.ioException() != null) {
                throw scanner.ioException();
            }
        }

        return metin.toString();
    }

}
