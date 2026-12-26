package tr.bmt209.io;

import tr.bmt209.repository.KayitMerkezi;
import java.io.IOException;
import java.util.Objects;
public final class OtomatikKayitThread extends Thread {
    private static final long KAYIT_ARALIGI = 30_000;
    private final KayitMerkezi merkez;
    private final JsonDosya jsonDosya;
    private boolean calisiyor = true;

    public OtomatikKayitThread(JsonDosya jsonDosya){
        super("OtomatikKayitThread");
        this.merkez = KayitMerkezi.getInstance();
        this.jsonDosya = Objects.requireNonNull(jsonDosya);
    }
    public void kaydet() throws IOException{
        synchronized(jsonDosya) {
            JsonDosya.Kayitlar kayitlar = merkez.anlikGoruntuAl();

            jsonDosya.kaydet(kayitlar.araclar(),kayitlar.hasarlar(),
            kayitlar.ekspertizler());
        }
    }
    @Override
    public void run() {
        while(true){
            synchronized (this) {
                if(!calisiyor){
                    return;
                }
                try {
                    wait(KAYIT_ARALIGI);
                }
                catch (InterruptedException e){
                    interrupt();
                    return;
                }
                if(!calisiyor){
                    return;
                }
            }
            try {
                kaydet();
            }
            catch (IOException | RuntimeException e){
                System.err.println("Otomatik kayıt başarısız: "+e.getMessage());
            }
        }
    }
    public synchronized void durdur(){
        calisiyor = false;
        notifyAll();
    }
}
