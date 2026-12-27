package tr.bmt209.io;

import com.google.gson.*;


import tr.bmt209.model.Arac;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.hasar.Hasar;

import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import java.util.ArrayList;
import java.io.StringReader;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.util.HashSet;
import java.util.Set;

// JSON kayıtlarının okunmasını, doğrulanmasını ve güvenli biçimde saklanmasını yönetir.
public class JsonDosya {

    private final Path dosyaYolu;
    private final Gson gson;

    // Araç, hasar ve ekspertiz listelerini bir arada tutar.
    public record Kayitlar(
            List<Arac> araclar,
            List<Hasar> hasarlar,
            List<Ekspertiz> ekspertizler
    ) {
        // Kayıt listelerinin değiştirilemez kopyalarını oluşturur.
        public Kayitlar {
            araclar = List.copyOf(araclar);
            hasarlar = List.copyOf(hasarlar);
            ekspertizler = List.copyOf(ekspertizler);
        }
    }

    // Dosya yolunu ve Gson yapılandırmasını başlatır.
    public JsonDosya(Path dosyaYolu) {
        this.dosyaYolu = Objects.requireNonNull(dosyaYolu)
                .toAbsolutePath().normalize();

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(
                        LocalDate.class,
                        (JsonSerializer<LocalDate>)
                                (tarih, tip, context) ->
                                        new JsonPrimitive(tarih.toString())
                )
                .create();
    }

    // Kayıtları JSON dosyasına yazar.
    public synchronized void kaydet(
            List<Arac> araclar,
            List<Hasar> hasarlar,
            List<Ekspertiz> ekspertizler

    ) throws IOException {
        // Mevcut dosya bozuksa üzerine yazma.
        oku();

        // Kaydedilecek kayıtları kontrol et.
        try {
            kayitlariDogrula(
                    new Kayitlar(araclar, hasarlar, ekspertizler)
            );

        } catch (RuntimeException e) {
            throw new IOException(
                    "Kaydedilecek veriler geçersiz.", e
            );
        }

        JsonObject kok = new JsonObject();

        JsonArray aracDizisi = new JsonArray();
        JsonArray hasarDizisi = new JsonArray();
        JsonArray ekspertizDizisi = new JsonArray();

        for (Arac arac : araclar) {
            JsonObject nesne = gson.toJsonTree(arac)
                    .getAsJsonObject();

            nesne.addProperty(
                    "altTur", arac.getClass().getSimpleName()
            );

            aracDizisi.add(nesne);
        }

        for (Hasar hasar : hasarlar) {
            JsonObject nesne = gson.toJsonTree(hasar)
                    .getAsJsonObject();

            nesne.addProperty(
                    "altTur", hasar.getClass().getSimpleName()
            );

            nesne.addProperty(
                    "parcaTutari", hasar.parcaTutari()
            );

            nesne.addProperty(
                    "iscilikTutari", hasar.iscilikTutari()
            );

            nesne.addProperty(
                    "toplamMaliyet", hasar.toplamMaliyet()
            );

            hasarDizisi.add(nesne);
        }

        for (Ekspertiz ekspertiz : ekspertizler) {
            ekspertizDizisi.add(
                    gson.toJsonTree(ekspertiz)
            );
        }

        kok.add("araclar", aracDizisi);
        kok.add("hasarlar", hasarDizisi);
        kok.add("ekspertizler", ekspertizDizisi);

        dosyayaYaz(gson.toJson(kok));
    }

    // Önce geçici dosyaya yazar, ardından asıl dosyayı değiştirir.
    private void dosyayaYaz(String icerik) throws IOException {

        Path klasor = dosyaYolu.getParent();

        Files.createDirectories(klasor);

        Path gecici = Files.createTempFile(
                klasor, "kayitlar-", ".tmp"
        );

        try {
            Files.writeString(
                    gecici, icerik, StandardCharsets.UTF_8
            );

            Files.move(
                    gecici,
                    dosyaYolu,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );

        } finally {
            Files.deleteIfExists(gecici);
        }
    }

    // JSON dosyasındaki kayıtları yeniden oluşturur.
    public synchronized Kayitlar oku() throws IOException {

        String icerik;

        try {
            icerik = Files.readString(
                    dosyaYolu, StandardCharsets.UTF_8
            );

        } catch (NoSuchFileException e) {
            // İlk çalıştırmada kayıt dosyası olmayabilir.
            return new Kayitlar(
                    List.of(), List.of(), List.of()
            );
        }

        try (JsonReader okuyucu =
                     new JsonReader(new StringReader(icerik))) {

            okuyucu.setLenient(false);

            JsonElement veri = gson.getAdapter(JsonElement.class)
                    .read(okuyucu);

            if (okuyucu.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException(
                        "JSON sonunda geçersiz veri var."
                );
            }

            JsonObject kok = veri.getAsJsonObject();

            List<Arac> araclar = new ArrayList<>();
            List<Hasar> hasarlar = new ArrayList<>();
            List<Ekspertiz> ekspertizler = new ArrayList<>();

            for (JsonElement eleman : diziOku(kok, "araclar")) {
                araclar.add(JsonKayitOkuyucu.aracOku(
                        eleman.getAsJsonObject()
                ));
            }

            for (JsonElement eleman : diziOku(kok, "hasarlar")) {
                hasarlar.add(JsonKayitOkuyucu.hasarOku(
                        eleman.getAsJsonObject()
                ));
            }

            for (JsonElement eleman : diziOku(kok, "ekspertizler")) {
                ekspertizler.add(JsonKayitOkuyucu.ekspertizOku(
                        eleman.getAsJsonObject()
                ));
            }

            Kayitlar kayitlar = new Kayitlar(
                    araclar, hasarlar, ekspertizler
            );

            kayitlariDogrula(kayitlar);

            return kayitlar;

        } catch (IOException | RuntimeException e) {
            throw new IOException(
                    "JSON kayıt dosyası bozuk veya geçersiz: "
                            + dosyaYolu, e
            );
        }
    }

    // Zorunlu kayıt dizilerini kontrol eder.
    private JsonArray diziOku(JsonObject kok, String alan) {

        if (!kok.has(alan) || !kok.get(alan).isJsonArray()) {
            throw new IllegalArgumentException(
                    "Eksik veya geçersiz kayıt dizisi: " + alan
            );
        }

        return kok.getAsJsonArray(alan);
    }


    // Kayıt kimliklerini ve araç ilişkilerini kontrol eder.
    private void kayitlariDogrula(Kayitlar kayitlar) {

        Set<Long> aracIdleri = new HashSet<>();
        Set<Long> hasarIdleri = new HashSet<>();
        Set<Long> ekspertizIdleri = new HashSet<>();

        for (Arac arac : kayitlar.araclar()) {

            if (!aracIdleri.add(arac.getAracId())) {
                throw new IllegalArgumentException(
                        "Tekrarlanan araç ID: " + arac.getAracId()
                );
            }
        }

        for (Hasar hasar : kayitlar.hasarlar()) {

            if (!hasarIdleri.add(hasar.getKayitId())) {
                throw new IllegalArgumentException(
                        "Tekrarlanan hasar ID: " + hasar.getKayitId()
                );
            }

            if (!aracIdleri.contains(hasar.getAracId())) {
                throw new IllegalArgumentException(
                        "Hasarın bağlı olduğu araç bulunamadı."
                );
            }
        }

        for (Ekspertiz ekspertiz : kayitlar.ekspertizler()) {

            if (!ekspertizIdleri.add(ekspertiz.getKayitId())) {
                throw new IllegalArgumentException(
                        "Tekrarlanan ekspertiz ID: "
                                + ekspertiz.getKayitId()
                );
            }

            if (!aracIdleri.contains(ekspertiz.getAracId())) {
                throw new IllegalArgumentException(
                        "Ekspertizin bağlı olduğu araç bulunamadı."
                );
            }
        }
    }

}
