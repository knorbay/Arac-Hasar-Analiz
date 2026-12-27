package tr.bmt209.util;

import tr.bmt209.model.Arac;

import java.util.Comparator;
//Araçları fiyatlarına göre karşılaştırır
public class FiyatComparator implements Comparator<Arac> {
    @Override
    public int compare(Arac arac1, Arac arac2) {
        return arac1.getPiyasaDegeri().compareTo(arac2.getPiyasaDegeri());
    }
}
