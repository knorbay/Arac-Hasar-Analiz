package tr.bmt209.service;

import tr.bmt209.model.hasar.Hasar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.exception.KayitBulunamadiException;
import java.math.BigDecimal;

// Hasar geçmişini araç bazında gruplandırır ve güncel onarım maliyetini hesaplar.
public class HasarServisi {

    private final KayitMerkezi merkez = KayitMerkezi.getInstance();

    // Hasarları araç ID'sine göre gruplandırır.
    public Map<Long, List<Hasar>> gecmisiGrupla(List<Hasar> hasarlar) {
        Map<Long, List<Hasar>> gecmis = new HashMap<>();

        for (Hasar hasar : hasarlar) {
            gecmis.computeIfAbsent(
                    hasar.getAracId(),
                    id -> new ArrayList<>()
            ).add(hasar);
        }

        // Her aracın hasarlarını yeniden eskiye sıralar.
        for (Map.Entry<Long, List<Hasar>> kayit : gecmis.entrySet()) {
            kayit.getValue().sort(
                    Comparator.comparing(Hasar::getTarih).reversed()
            );
        }

        return gecmis;
    }


    // Yeni hasar kaydı ekler.
    public void hasarEkle(Hasar hasar)
            throws KayitBulunamadiException {
        merkez.hasarEkle(hasar);
    }

    // ID ile hasar kaydı arar.
    public Hasar hasarAra(long kayitId)
            throws KayitBulunamadiException {

        Hasar hasar = merkez.hasarAra(kayitId);

        if (hasar == null) {
            throw new KayitBulunamadiException(
                    "Hasar bulunamadı: " + kayitId
            );
        }

        return hasar;
    }

    // Hasar bilgilerini günceller.
    public void hasarGuncelle(Hasar hasar)
            throws KayitBulunamadiException {
        merkez.hasarGuncelle(hasar);
    }

    // Hasar kaydını siler.
    public boolean hasarSil(long kayitId) {
        return merkez.hasarSil(kayitId);
    }

    // Aracın bütün hasar geçmişini getirir.
    public List<Hasar> hasarGecmisi(long aracId)
            throws KayitBulunamadiException {

        if (!merkez.aracVarMi(aracId)) {
            throw new KayitBulunamadiException(
                    "Araç bulunamadı: " + aracId
            );
        }

        return gecmisiGrupla(merkez.hasarlariListele())
                .getOrDefault(aracId, List.of());
    }

    // Sadece ödenmemiş hasarların maliyetini toplar.
    public BigDecimal guncelMaliyet(long aracId)
            throws KayitBulunamadiException {

        BigDecimal toplam = BigDecimal.ZERO;

        for (Hasar hasar : hasarGecmisi(aracId)) {
            if (!hasar.isOdendi()) {
                toplam = toplam.add(hasar.toplamMaliyet());
            }
        }

        return toplam;
    }


}
