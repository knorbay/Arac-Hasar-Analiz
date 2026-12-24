package tr.bmt209.repository;
import tr.bmt209.model.Arac;
import java.util.List;
import tr.bmt209.util.AracDogrulayici;
public final class KayitMerkezi {
    private static final KayitMerkezi INSTANCE = new KayitMerkezi();
    private final KayitDeposu<Arac>aracDeposu;
    private KayitMerkezi(){
        aracDeposu = new KayitDeposu<>();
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
}