package tr.bmt209.repository;
import tr.bmt209.model.Arac;
import java.util.List;
import tr.bmt209.util.AracDogrulayici;
import tr.bmt209.model.hasar.Hasar;
import tr.bmt209.exception.GecersizHasarException;
import tr.bmt209.exception.KayitBulunamadiException;
public final class KayitMerkezi {
    private static final KayitMerkezi INSTANCE = new KayitMerkezi();
    private final KayitDeposu<Arac>aracDeposu;
    private final KayitDeposu<Hasar> hasarDeposu;
    private KayitMerkezi() {
        aracDeposu = new KayitDeposu<>();
        hasarDeposu = new KayitDeposu<>();
    }
    public static KayitMerkezi getInstance(){
        return INSTANCE;
    }
    public void aracEkle(Arac arac){
        AracDogrulayici.dogrula(arac);
        aracDeposu.ekle(arac.getAracId(),arac);
    }
    public Arac aracAra(long aracId){
        return aracDeposu.ara(aracId);
    }
    public boolean aracSil(long aracId){
        return aracDeposu.sil(aracId);
    }
    public void aracGuncelle(Arac arac){
        AracDogrulayici.dogrula(arac);
        aracDeposu.guncelle(arac.getAracId(),arac);
    }
    public List<Arac> araclariListele(){
        return aracDeposu.listele();
    }
    public boolean aracVarMi(long aracId){
        return aracDeposu.kayitVarMi(aracId);
    }
    public int aracSayisi() {
        return aracDeposu.kayitSayisi();
    }


    // Hasarı merkezi depoya ekler.
    public void hasarEkle(Hasar hasar)
            throws KayitBulunamadiException {

        hasariDogrula(hasar);
        hasarDeposu.ekle(hasar.getKayitId(), hasar);
    }

    // Kayıt ID'sine göre hasarı bulur.
    public Hasar hasarAra(long kayitId) {
        return hasarDeposu.ara(kayitId);
    }

    // Mevcut hasar kaydını günceller.
    public void hasarGuncelle(Hasar hasar)
            throws KayitBulunamadiException {

        hasariDogrula(hasar);

        if (!hasarVarMi(hasar.getKayitId())) {
            throw new KayitBulunamadiException(
                    "Güncellenecek hasar bulunamadı."
            );
        }

        hasarDeposu.guncelle(hasar.getKayitId(), hasar);
    }

    // Hasar kaydını siler.
    public boolean hasarSil(long kayitId) {
        return hasarDeposu.sil(kayitId);
    }

    // Tüm hasar kayıtlarını listeler.
    public List<Hasar> hasarlariListele() {
        return hasarDeposu.listele();
    }

    // Hasar kaydının varlığını kontrol eder.
    public boolean hasarVarMi(long kayitId) {
        return hasarDeposu.kayitVarMi(kayitId);
    }

    public int hasarSayisi() {
        return hasarDeposu.kayitSayisi();
    }

    // Hasarın kayıtlı bir araca ait olduğunu kontrol eder.
    private void hasariDogrula(Hasar hasar)
            throws KayitBulunamadiException {

        if (hasar == null) {
            throw new GecersizHasarException(
                    "Hasar boş olamaz."
            );
        }

        if (!aracVarMi(hasar.getAracId())) {
            throw new KayitBulunamadiException(
                    "Araç bulunamadı: " + hasar.getAracId()
            );
        }
    }

}