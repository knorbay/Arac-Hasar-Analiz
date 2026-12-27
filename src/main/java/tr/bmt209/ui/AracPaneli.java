package tr.bmt209.ui;

import tr.bmt209.model.*;
import tr.bmt209.exception.GecersizAracException;
import tr.bmt209.repository.KayitMerkezi;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

//Swing arayüzü üzerinden araç ekleme ve güncelleme işlemlerini
// yapar. Seçilen araç türüne göre giriş panellerini dinamik oluşturur
public class AracPaneli extends JPanel {
    private final KayitMerkezi merkez = KayitMerkezi.getInstance();
    private final JComboBox<AracTuru> turSecimi =  new JComboBox<>(AracTuru.values());
    private final JPanel alanPaneli = new JPanel(new GridLayout(0,2,8,8));
    private final Map<String,JTextField> alanlar = new LinkedHashMap<>();
    public AracPaneli(){
        setLayout(new BorderLayout(10,10));
        add(turSecimi,BorderLayout.NORTH);
        add(new JScrollPane(alanPaneli),BorderLayout.CENTER);
        JButton kaydetBtn = new JButton("Kaydet/Güncelle");
        add(kaydetBtn,BorderLayout.SOUTH);
        turSecimi.addActionListener(e -> alanlariOlustur());
        kaydetBtn.addActionListener(e -> aracKaydet());
        alanlariOlustur();
    }
    private void alanEkle(String ... isimler){
        for(String isim : isimler){
            JTextField alan = new JTextField(15);
            alanlar.put(isim,alan);
            alanPaneli.add(new JLabel(isim));
            alanPaneli.add(alan);
        }
    }
    private void alanlariOlustur(){
        alanlar.clear();
        alanPaneli.removeAll();
        alanEkle("Araç ID","Marka","Model","Model yılı","Kilometre","Fiyat");
        AracTuru tur = (AracTuru) turSecimi.getSelectedItem();

        if(tur == AracTuru.SUV_ARAZI){
            alanEkle("Dört çeker(E/H)","Yerden yükseklik","Bagaj hacmi","Yakıt tipi");
        }
        else{
            alanEkle("Kapı sayısı","Koltuk sayısı","Kasa tipi","Otomatik vites(E/H)");
            if(tur == AracTuru.ICTEN_YANMALI)
            {
                alanEkle("Motor gücü","Motor hacmi","Yakıt tüketimi"
                        ,"Depo kapasitesi","Yakıt tipi");
            }
            else{
                alanEkle("Batarya kapasitesi","Batarya sağlığı"
                        ,"Enerji tüketimi","Hızlı şarj(E/H)");
            }

        }
        alanPaneli.revalidate();
        alanPaneli.repaint();
    }
    private String oku(String isim){
        return alanlar.get(isim).getText().trim();
    }
    private int tamSayiOku(String isim){
        return Integer.parseInt(oku(isim));
    }
    private double ondalikOku(String isim){
        return Double.parseDouble(oku(isim).replace(",","."));
    }
    private boolean evetMi(String isim){
        String cevap = oku(isim);
        if(cevap.equalsIgnoreCase("E")){
            return true;
        }
        if (cevap.equalsIgnoreCase("H")){
            return false;
        }
        throw new IllegalArgumentException(isim + "için E veya H giriniz.");
    }
    private Arac aracOlustur(){
        long id = Long.parseLong(oku("Araç ID"));
        String marka = oku("Marka");
        String model = oku("Model");
        int yil = tamSayiOku("Model yılı");
        int km = tamSayiOku("Kilometre");
        BigDecimal fiyat = new BigDecimal(oku("Fiyat").replace(",","."));

        AracTuru tur = (AracTuru) turSecimi.getSelectedItem();
        return switch (tur){
            case ICTEN_YANMALI -> new IctenYanmaliOtomobil(id,marka,model,yil,km,fiyat,
                    tamSayiOku("Kapı sayısı"),tamSayiOku("Koltuk sayısı"),
                    oku("Kasa tipi"),evetMi("Otomatik vites(E/H)"),
                    tamSayiOku("Motor hacmi"),tamSayiOku("Motor gücü"),
                    ondalikOku("Yakıt tüketimi"), ondalikOku("Depo kapasitesi"),
                    oku("Yakıt tipi"));
            case ELEKTRIKLI -> new ElektrikliOtomobil(id,marka,model,yil,km,fiyat,
                    tamSayiOku("Kapı sayısı"),tamSayiOku("Koltuk sayısı"),
                    oku("Kasa tipi"),evetMi("Otomatik vites(E/H)"),
                    ondalikOku("Batarya kapasitesi"),ondalikOku("Batarya sağlığı"),
                    ondalikOku("Enerji tüketimi"),evetMi("Hızlı şarj(E/H)"));
            case SUV_ARAZI -> new SuvAraziAraci(id,marka,model,yil,km,fiyat,
                    evetMi("Dört çeker(E/H)"),ondalikOku("Yerden yükseklik"),
                    ondalikOku("Bagaj hacmi"),oku("Yakıt tipi"));
        };
    }
    private void aracKaydet() {
        try{
            Arac arac = aracOlustur();
            if(merkez.aracVarMi(arac.getAracId())){
                int cevap = JOptionPane.showConfirmDialog(this,
                        "Araç zaten kayıtlı, güncelleme yapılsın mı ?","Güncelleme",
                        JOptionPane.YES_NO_OPTION);
                if(cevap != JOptionPane.YES_OPTION){return ;}
                merkez.aracGuncelle(arac);
            }
            else {merkez.aracEkle(arac);}

            JOptionPane.showMessageDialog(this,"Araç başarıyla kaydedildi.");
        }
        catch (GecersizAracException | IllegalArgumentException e){
            JOptionPane.showMessageDialog(this,e.getMessage(),
                    "Giriş hatası",JOptionPane.WARNING_MESSAGE);
        }
    }
}
