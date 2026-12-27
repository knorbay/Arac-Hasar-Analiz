package tr.bmt209.app;
import tr.bmt209.model.*;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.exception.GecersizAracException;
import tr.bmt209.util.*;
import java.math.BigDecimal;
import java.util.*;
import tr.bmt209.service.DegerlemeServisi;
import tr.bmt209.service.AlimAnalizi;
import tr.bmt209.service.HasarServisi;
import tr.bmt209.exception.KayitBulunamadiException;
//Konsol üzerinden araç kayıt ve listeleme işlemlerini yönetir
//Degerleme servisi, alım analizi ve araçları karşılaştırma sonuçlarını gösterir
public class AracMenusu {
    private final Scanner scanner;
    private final KayitMerkezi merkez;
    private final HasarServisi hasarServisi = new HasarServisi();
    public AracMenusu(Scanner scanner){
        this.scanner = scanner;
        this.merkez = KayitMerkezi.getInstance();
    }
    public void aracEkleGuncelle(){
        try
            {
            long id = Long.parseLong(oku("Araç ID: "));
            boolean mevcut = merkez.aracVarMi(id);
            if (mevcut){
                System.out.println("Mevcut araç güncellenecek.");
                if(!oku("Onaylıyor musunuz?(E/H): ")
                        .equalsIgnoreCase("E")) {
                    return;
                }
            }
            Arac arac= aracBilgileriniAl(id);
            if(mevcut){
                merkez.aracGuncelle(arac);
                System.out.println("Araç güncellendi.");
            }
            else{
                merkez.aracEkle(arac);
                System.out.println("Araç kaydedildi.");
            }
    }
        catch (GecersizAracException e){
            System.out.println(e.getMessage());
        }
        catch (IllegalArgumentException e){
            System.out.println("Hatalı giriş."+e.getMessage());
        }
    }
    private Arac aracBilgileriniAl(long id){
        AracTuru[] turler = AracTuru.values();
        for(int i = 0; i < turler.length; i++){
            System.out.println((i+1)+"-"+turler[i]);
        }
        byte secim = Byte.parseByte(oku("Araç türü: " ));
        if(secim<1||secim>turler.length){
            throw new GecersizAracException("Geçersiz araç türü");
        }
        AracTuru tur = turler[secim-1];
        String marka = oku("Marka: ");
        String model = oku("Model: ");
        short yil = Short.parseShort(oku("Model yılı: "));
        int km = tamSayiOku("Kilometre: ");
        BigDecimal fiyat = new BigDecimal(oku("Fiyat: ").replace(",","."));
        if(tur==AracTuru.SUV_ARAZI){
            return new SuvAraziAraci(id,marka,model,yil,km,fiyat,
                    evetMi("Dört çeker mi?(E/H)"),
                    ondalikliOKu("Yerden yükseklik(cm): "),
                    ondalikliOKu("Bagaj hacmi(L): "),
                    oku("Yakıt tipi: "));
        }
        int kapi= tamSayiOku("Kapı sayısı: ");
        int koltuk = tamSayiOku("Koltuk sayısı: ");
        String kasa =  oku("Kasa tipi: ");
        boolean otomatik = evetMi("Otomatik vite mi?(E/H): ");
        if(tur==AracTuru.ICTEN_YANMALI){
            return new IctenYanmaliOtomobil(id,marka,model,yil,km,fiyat,
                    kapi,koltuk,kasa,otomatik,
                    tamSayiOku("Motor hacmi(cc): "),
                    tamSayiOku("Motor gücü(HP): "),
                    ondalikliOKu("Yakıt tüketimi(L/100km): "),
                    ondalikliOKu("Depo kapasitesi(L): "),
                    oku("Yakıt tipi: "));
        }
        return new ElektrikliOtomobil(id,marka,model,yil,km,fiyat,
                kapi,koltuk,kasa,otomatik,
                ondalikliOKu("Batarya kapasitesi(kWh): "),
                ondalikliOKu("Batarya sağlığı(%): "),
                ondalikliOKu("Enerji tüketimi(kWh/100km): "),
                evetMi("Hızlı şarj desteği var mı?(E/H): "));
    }
    private String oku(String mesaj){
        System.out.print(mesaj);
        return scanner.nextLine().trim();
    }
    private int tamSayiOku(String mesaj){
        return Integer.parseInt(oku(mesaj));
    }
    private double ondalikliOKu(String mesaj){
        return Double.parseDouble(oku(mesaj).replace(",", "."));
    }
    private boolean evetMi(String mesaj){
        String cevap = oku(mesaj);
        if(cevap.length() == 1) {
            char secim = Character.toUpperCase(cevap.charAt(0));
            if (secim == 'E') {
                return true;
            }
            if (secim == 'H') {
                return false;
            }
        }
        throw new IllegalArgumentException("E veya H giriniz.");
    }
    private Arac aracSec() throws KayitBulunamadiException{
        long id = Long.parseLong(oku("Araç ID: "));
        Arac arac = merkez.aracAra(id);
        if(arac == null){
            throw new KayitBulunamadiException("Araç bulunamadı");
        }
        return arac;
    }
    private DegerlemeServisi degerlemeOlustur(Arac arac) throws KayitBulunamadiException{
        return new DegerlemeServisi(arac,hasarServisi.hasarGecmisi(arac.getAracId()));
    }
    private void paraYazdir(String baslik,BigDecimal tutar){
        System.out.println(baslik+ ParaFormatlayici.formatla(tutar));
    }
    public void degerKaybiHesapla(){
        try{
            DegerlemeServisi degerleme = degerlemeOlustur(aracSec());
            System.out.println("Değer kaybı oranı: %"+ degerleme.kayipOrani()
                    .movePointRight(2).stripTrailingZeros().toPlainString());

            paraYazdir("Piyasa değeri: ",degerleme.piyasaDegeri());
            paraYazdir("Değer kaybı: ",degerleme.degerKaybi());
            paraYazdir("Düzeltilmiş değer: ",degerleme.duzeltilmisDeger());
        }
        catch (KayitBulunamadiException | IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
    }
    public void alimAnaliziYap(){
        try{
            Arac arac = aracSec();
            DegerlemeServisi degerleme = degerlemeOlustur(arac);
            BigDecimal fiyat = new  BigDecimal(oku("İstenilen satış fiyatı: ")
                    .replace(",", "."));
            AlimAnalizi analiz = new AlimAnalizi(degerleme,
                    fiyat, arac.getAracId());
            paraYazdir("Satış fiyatı: ",fiyat);
            paraYazdir("Onarım maliyeti: ",analiz.onarimMaliyeti());
            paraYazdir("Toplam alım maliyeti: ", analiz.toplamAlimMaliyeti());
            paraYazdir("Düzeltilmiş değer: ",degerleme.duzeltilmisDeger());
            paraYazdir("Ekonomik farkı: ",analiz.maliyetFarki());
            System.out.println(analiz.riskDurumu());

        }catch (KayitBulunamadiException | IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
    }
    public void gecmisHasarEtkisi(){
        try {

            Arac arac = aracSec();
            var hasarlar = hasarServisi.hasarGecmisi(arac.getAracId());
            var guncelHasarlar = hasarlar.stream().
                    filter(hasar -> !hasar.isOdendi()).toList();
            DegerlemeServisi tumHasarlar = new DegerlemeServisi(arac,hasarlar);
            DegerlemeServisi guncelDegerleme = new DegerlemeServisi(arac,guncelHasarlar);
                BigDecimal gecmisEtkisi =
                        tumHasarlar.degerKaybi().subtract(guncelDegerleme.degerKaybi());
            System.out.println("Toplam hasar sayısı: "+hasarlar.size());
            System.out.println("Ödenmiş hasar sayısı:" +
                    (hasarlar.size()-guncelHasarlar.size()));
            paraYazdir("Toplam değer kaybı: ",tumHasarlar.degerKaybi());
            paraYazdir("Güncel hasarların değer kaybı: ",guncelDegerleme.degerKaybi());
            paraYazdir("Geçmiş hasarların ek etkisi: ",gecmisEtkisi);
        }
        catch (KayitBulunamadiException | IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
    }


    public void aracListele(){
        //Aynı ID'ye sahip araçların tekrarlanmasını önler
        Set<Arac> benzersizAraclar = new HashSet<>(merkez.araclariListele());
        List<Arac> araclar = new ArrayList<>(benzersizAraclar);
        if (araclar.isEmpty()){
            System.out.println("Kayıtlı araç bulunamadı.");
            return;
        }
        try{
            System.out.println("1- Tüm araçlar");
            System.out.println("2- İçten yanmalı otomobiller");
            System.out.println("3- Elektrikli otomobiller");
            System.out.println("4- Suv/Arazi araçları");
            int filtre = tamSayiOku("Filtre seçiniz");

            switch (filtre){
                case 1 -> {}
                case 2 -> {araclar = new ArrayList<>(
                        KoleksiyonUtil.tureGoreFiltrele(
                                araclar,IctenYanmaliOtomobil.class)

                );}
                case 3 -> {araclar = new ArrayList<>(
                        KoleksiyonUtil.tureGoreFiltrele(
                                araclar,ElektrikliOtomobil.class
                        )
                );}
                case 4 -> {araclar = new ArrayList<>(
                        KoleksiyonUtil.tureGoreFiltrele(
                                araclar,SuvAraziAraci.class)
                );}
                default -> throw new IllegalArgumentException("Geçersiz filtre seçimi(1-4)");
            }
            if(araclar.isEmpty()){
                System.out.println("Bu türde araç bulunamadı.");
                return;
            }
            System.out.println("1- ID'ye göre sırala");
            System.out.println("2- Fiyata göre sırala");
            System.out.println("3- Kilometreye göre sırala");
            int siralama = tamSayiOku("Sıralama seçiniz: ");
            switch (siralama){
                case 1 -> {
                    Collections.sort(araclar);
                }
                case 2 -> {
                    araclar.sort(new FiyatComparator());
                }
                case 3 -> {
                    araclar.sort(new KilometreComparator());
                }
                default -> throw new IllegalArgumentException("Geçersiz sıralama seçimi (1-3)");
            }
            KoleksiyonUtil.listeYazdir(araclar);
            System.out.println("Toplam araç: "+ araclar.size());
        }
        catch (IllegalArgumentException e){
            System.out.println("Hatalı giriş: "+e.getMessage());
        }
    }
    public void aracKarsilastir(){
        try {
            System.out.println("Birinci araç:");
            Arac birinci = aracSec();
            System.out.println("İkinci araç:");
            Arac ikinci = aracSec();
            if(birinci.getAracId()==ikinci.getAracId()){
                throw new IllegalArgumentException("İki farklı araç seçiniz");
            }
            DegerlemeServisi s1 = degerlemeOlustur(birinci);
            DegerlemeServisi s2 = degerlemeOlustur(ikinci);
            karsilastirmaBilgisiYazdir(birinci,s1);
            karsilastirmaBilgisiYazdir(ikinci,s2);
            int sonuc = s1.kayipOrani().compareTo(s2.kayipOrani());
            if(sonuc==0){
                System.out.println("Değer kayıp oranları eşit");
            }
            else {
                Arac avantajli = sonuc < 0 ? birinci : ikinci;
                System.out.println("Değer kaybı oranı daha küçük araç: " +
                        avantajli.getMarka()+" "+avantajli.getModel());
            }

        }
        catch (KayitBulunamadiException|IllegalArgumentException e){
            System.out.println(e.getMessage());
        }
    }
    private void karsilastirmaBilgisiYazdir(Arac arac, DegerlemeServisi degerleme)
    throws KayitBulunamadiException{
        System.out.println("\n" + arac.getMarka()
        + " " + arac.getModel());
        System.out.println("Hasar sayısı: "+ hasarServisi.hasarGecmisi(arac.getAracId()).size());
        System.out.println("Değer kaybı oranı: %" + degerleme.kayipOrani().
                        movePointRight(2).stripTrailingZeros().toPlainString());
        paraYazdir("Piyasa değeri: ",degerleme.piyasaDegeri());
        paraYazdir("Değer kaybı: ",degerleme.degerKaybi());
        paraYazdir("Düzeltilmiş değer: ",degerleme.duzeltilmisDeger());
        paraYazdir("Onarım maliyeti: ",hasarServisi.guncelMaliyet(arac.getAracId()));
        int yas = java.time.Year.now().getValue() - arac.getModelYili();
        float yillikOrtalamaKilometre = (float) arac.getKilometre() / Math.max(1,yas);
        System.out.printf("Tahmini yıllık ortalama km: %.1f%n",yillikOrtalamaKilometre);
        int binKm = arac.getKilometre()/1000;
        int kalanKm = arac.getKilometre() % 1000;
        System.out.println("Kilometre: "+ binKm +" bin " + kalanKm + " km");
    }
}

