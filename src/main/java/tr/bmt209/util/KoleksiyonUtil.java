package tr.bmt209.util;
import tr.bmt209.model.Arac;
import java.util.ArrayList;
import java.util.List;

//Koleksiyonları filtreleme , kopyalama ve listeleme işlemlerini sağlar
//Generic metotlar sayesinde farklı veri tipleriyle çalışabilir
public final class KoleksiyonUtil {
    private KoleksiyonUtil() {}
    public static <T extends Arac> List<T> tureGoreFiltrele(
            List<Arac> araclar, Class<T> tur){
        List<T> sonuc = new ArrayList<>();
        for (Arac arac : araclar) {
            if (tur.isInstance(arac)) {
                sonuc.add(tur.cast(arac));
            }
        }
        return sonuc;
    }
    public static <E> List<E> listeKopyala(List<E> liste){
        return new ArrayList<>(liste);
    }
    public static void listeYazdir(List<?> liste){
        for(Object eleman : liste){
            System.out.println(eleman);
        }
    }

}
