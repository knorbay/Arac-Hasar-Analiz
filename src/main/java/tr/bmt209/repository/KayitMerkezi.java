package tr.bmt209.repository;
import tr.bmt209.model.Arac;
import java.util.List;
import tr.bmt209.util.AracDogrulayici;
import tr.bmt209.model.hasar.Hasar;
import tr.bmt209.exception.GecersizHasarException;
import tr.bmt209.exception.KayitBulunamadiException;
import tr.bmt209.model.Ekspertiz;
import tr.bmt209.io.JsonDosya;
import tr.bmt209.util.KayitKopyalayici;
/*
Araç , hasar ve ekspertiz kayıtlarını merkezi olarak yönetir.
Singleton nedeniyle tek bir kayıt merkezi sağlar
*/
public final class KayitMerkezi {
    private static final KayitMerkezi INSTANCE = new KayitMerkezi();
    private final KayitDeposu<Arac>aracDeposu;
    private final KayitDeposu<Hasar> hasarDeposu;
    private final KayitDeposu<Ekspertiz> ekspertizDeposu;
    private KayitMerkezi() {
        aracDeposu = new KayitDeposu<>();
        hasarDeposu = new KayitDeposu<>();
        ekspertizDeposu = new KayitDeposu<>();
    }
    public static KayitMerkezi getInstance(){
        return INSTANCE;
    }
    public synchronized void aracEkle(Arac arac){
        AracDogrulayici.dogrula(arac);
        aracDeposu.ekle(arac.getAracId(),arac);
    }
    public Arac aracAra(long aracId){
        return aracDeposu.ara(aracId);
    }
    public synchronized boolean aracSil(long aracId){
        boolean hasarVar= hasarlariListele().stream().
                anyMatch(h -> h.getAracId() == aracId);
        boolean ekspertizVar = ekspertizleriListele().stream()
                .anyMatch(e -> e.getAracId() == aracId);
        if(hasarVar || ekspertizVar){
            return false;
        }
        return aracDeposu.sil(aracId);
    }
    public synchronized void aracGuncelle(Arac arac){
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
    public synchronized void hasarEkle(Hasar hasar)
            throws KayitBulunamadiException {

        hasariDogrula(hasar);
        hasarDeposu.ekle(hasar.getKayitId(), hasar);
    }

    // Kayıt ID'sine göre hasarı bulur.
    public Hasar hasarAra(long kayitId) {
        return hasarDeposu.ara(kayitId);
    }

    // Mevcut hasar kaydını günceller.
    public synchronized void hasarGuncelle(Hasar hasar)
            throws KayitBulunamadiException {

        hasariDogrula(hasar);

        Hasar eski = hasarAra(hasar.getKayitId());

        if (eski == null) {
            throw new KayitBulunamadiException(
                    "Güncellenecek hasar bulunamadı."
            );
        }

        if (eski.getAracId() != hasar.getAracId()) {
            throw new GecersizHasarException(
                    "Hasarın bağlı olduğu araç değiştirilemez."
            );
        }

        hasarDeposu.guncelle(hasar.getKayitId(), hasar);
    }

    // Hasar kaydını siler.
    public synchronized boolean hasarSil(long kayitId) {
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


    // Yeni ekspertiz kaydını ekler.
    public synchronized void ekspertizEkle(Ekspertiz ekspertiz)
            throws KayitBulunamadiException {

        ekspertiziDogrula(ekspertiz);
        ekspertizDeposu.ekle(ekspertiz.getKayitId(), ekspertiz);
    }

    public Ekspertiz ekspertizAra(long kayitId) {
        return ekspertizDeposu.ara(kayitId);
    }

    // Mevcut ekspertiz kaydını günceller.
    public synchronized void ekspertizGuncelle(Ekspertiz ekspertiz)
            throws KayitBulunamadiException {

        ekspertiziDogrula(ekspertiz);

        Ekspertiz eski = ekspertizAra(ekspertiz.getKayitId());

        if (eski == null) {
            throw new KayitBulunamadiException(
                    "Ekspertiz kaydı bulunamadı."
            );
        }

        if (eski.getAracId() != ekspertiz.getAracId()) {
            throw new IllegalArgumentException(
                    "Ekspertizin bağlı olduğu araç değiştirilemez."
            );
        }

        ekspertizDeposu.guncelle(
                ekspertiz.getKayitId(), ekspertiz
        );
    }

    public synchronized boolean ekspertizSil(long kayitId) {
        return ekspertizDeposu.sil(kayitId);
    }

    public List<Ekspertiz> ekspertizleriListele() {
        return ekspertizDeposu.listele();
    }

    public int ekspertizSayisi() {
        return ekspertizDeposu.kayitSayisi();
    }

    // Ekspertizin kayıtlı bir araca ait olduğunu kontrol eder.
    private void ekspertiziDogrula(Ekspertiz ekspertiz)
            throws KayitBulunamadiException {

        if (ekspertiz == null) {
            throw new IllegalArgumentException(
                    "Ekspertiz boş olamaz."
            );
        }

        if (!aracVarMi(ekspertiz.getAracId())) {
            throw new KayitBulunamadiException(
                    "Araç bulunamadı: " + ekspertiz.getAracId()
            );
        }
    }
    /*
    Kayıtlarıb ortak bir alanda bağımsız kopyalarını oluşturur
    Otomatik kayıt anında veri tutarlılığını sağlar
    */
    public synchronized JsonDosya.Kayitlar anlikGoruntuAl() {
        return new  JsonDosya.Kayitlar(araclariListele().stream().map(KayitKopyalayici::aracKopyala)
                .toList() , hasarlariListele().stream().map(KayitKopyalayici::hasarKopyala).
                toList(),ekspertizleriListele().stream().map(KayitKopyalayici::ekspertizKopyala).
                toList());
    }


}