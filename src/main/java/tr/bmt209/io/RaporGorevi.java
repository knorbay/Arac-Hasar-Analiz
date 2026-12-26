package tr.bmt209.io;

import tr.bmt209.model.Arac;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.model.hasar.Hasar;
import tr.bmt209.service.AnalizRaporu;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

// Rapor oluşturma ve kaydetme işlemini ayrı bir thread'de yürütür.
public final class RaporGorevi implements Runnable {

    private final Arac arac;
    private final List<Hasar> hasarlar;
    private final List<Ekspertiz> ekspertizler;
    private final Path hedef;

    private volatile boolean tamamlandi;
    private volatile Exception hata;

    public RaporGorevi(Arac arac,
                       List<Hasar> hasarlar,
                       List<Ekspertiz> ekspertizler,
                       Path hedef) {

        this.arac = Objects.requireNonNull(arac);
        this.hasarlar = List.copyOf(hasarlar);
        this.ekspertizler = List.copyOf(ekspertizler);
        this.hedef = Objects.requireNonNull(hedef);
    }

    @Override
    public void run() {

        try {
            AnalizRaporu rapor = new AnalizRaporu(
                    arac, hasarlar, ekspertizler
            );

            rapor.kaydet(hedef);

        } catch (IOException | RuntimeException e) {
            hata = e;

        } finally {
            tamamlandi = true;
        }
    }

    public boolean isTamamlandi() {
        return tamamlandi;
    }

    public boolean isBasarili() {
        return tamamlandi && hata == null;
    }

    public Exception getHata() {
        return hata;
    }

    public Path getHedef() {
        return hedef;
    }
}
