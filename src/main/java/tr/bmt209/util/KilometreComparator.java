package tr.bmt209.util;

import tr.bmt209.model.Arac;

import java.util.Comparator;
//Kilometrelere göre karşılaştırır
public class KilometreComparator implements Comparator<Arac> {
    @Override
    public int compare(Arac arac1, Arac arac2) {
        return Integer.compare(arac1.getKilometre(), arac2.getKilometre());
    }
}
