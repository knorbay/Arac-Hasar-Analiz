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

public class JsonDosya {

    private final Path dosyaYolu;
    private final Gson gson;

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
}
