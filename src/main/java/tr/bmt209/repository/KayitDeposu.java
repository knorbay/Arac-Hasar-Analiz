package tr.bmt209.repository;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
//Farklı tür kayıtların saklayan generic depo sınıfıdır
//Kayıt ekleme ,arama , güncelleme , silme ve listeleme işlemlerini yönetmekten sorumludur
public class KayitDeposu <T>{
    private final Map<Long,T> kayitlar= new HashMap<>();
    public synchronized void ekle(long id,T kayit){
        Objects.requireNonNull(kayit,"Kayıt boş olamaz.");
        if(id<=0) {
            throw new IllegalArgumentException("ID pozitif olmalıdır.");
        }
        if(kayitlar.containsKey(id)){
            throw new IllegalArgumentException("Bu ID zaten kayıtlı.");
        }
        kayitlar.put(id,kayit);
    }
    public synchronized T ara(long id){
        return kayitlar.get(id);
    }
    public synchronized void guncelle(long id,T kayit){
        Objects.requireNonNull(kayit,"Kayıt boş olamaz.");
        if(!kayitlar.containsKey(id)){
            throw new IllegalArgumentException("Güncellenecek kayıt bulunamadı.");
        }
        kayitlar.replace(id,kayit);
    }
    public synchronized boolean sil(long id){
        return kayitlar.remove(id) != null;
    }
    public synchronized List<T> listele(){
        return new ArrayList<>(kayitlar.values());
    }
    public synchronized boolean kayitVarMi(long id){
        return kayitlar.containsKey(id);
    }
    public synchronized int kayitSayisi(){
        return kayitlar.size();
    }
    public synchronized boolean bosMu(){
        return kayitlar.isEmpty();
    }
    public synchronized void temizle(){
        kayitlar.clear();
    }
}
