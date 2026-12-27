package tr.bmt209.ui;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

import tr.bmt209.model.Arac;
import tr.bmt209.repository.KayitMerkezi;
import tr.bmt209.service.AlimAnalizi;
import tr.bmt209.service.HasarServisi;
import tr.bmt209.service.DegerlemeServisi;
import tr.bmt209.util.ParaFormatlayici;
import tr.bmt209.exception.KayitBulunamadiException;


public class SonucPaneli extends JPanel {
    //Değerleme ve alım analizi sonuçlarını gösteren sınıf

    private final KayitMerkezi merkez = KayitMerkezi.getInstance();
    private final HasarServisi hasarServisi =  new HasarServisi();
    private final JComboBox<Long> birinciArac =  new JComboBox<>();
    private final JComboBox<Long> ikinciArac =  new JComboBox<>();
    private final JTextField fiyatAlani= new JTextField(12);
    private final JTextArea sonucAlani= new JTextArea();
    public SonucPaneli() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JPanel from = new JPanel(new GridLayout(0,2,8,8));
        from.add(new JLabel("Birinci araç ID:"));
        from.add(birinciArac);
        from.add(new JLabel("İkinci araç ID:"));
        from.add(ikinciArac);
        from.add(new JLabel("İstenilen satış fiyatı:"));
        from.add(fiyatAlani);
        JButton degerlemeBtn=new JButton("Değer kaybını hesapla");
        JButton alimBtn=new JButton("Alım analizi");
        JButton karsilastirBtn=new JButton("Araçları Karşılaştır");
        JButton yenileBtn=new JButton("Araçları Yenile");

        JPanel butonlar = new  JPanel(new GridLayout(2,2,8,8));
        butonlar.add(degerlemeBtn);
        butonlar.add(alimBtn);
        butonlar.add(karsilastirBtn);
        butonlar.add(yenileBtn);
        JPanel ustPanel = new  JPanel(new BorderLayout(8,8));
        ustPanel.add(from,BorderLayout.CENTER);
        ustPanel.add(butonlar,BorderLayout.SOUTH);
        sonucAlani.setEditable(false);
        sonucAlani.setLineWrap(true);
        sonucAlani.setWrapStyleWord(true);
        add(ustPanel,BorderLayout.NORTH);
        add(new JScrollPane(sonucAlani),BorderLayout.CENTER);
        degerlemeBtn.addActionListener(e -> degerlemeGoster());
        alimBtn.addActionListener(e -> alimAnaliziGoster());
        karsilastirBtn.addActionListener(e -> acarlariKarsilastir());
        yenileBtn.addActionListener(e -> yenile());
        birinciArac.addActionListener(e -> sonucAlani.setText(""));
        ikinciArac.addActionListener(e -> sonucAlani.setText(""));
        yenile();

    }
    public void yenile(){
        sonucAlani.setText("");
        birinciArac.removeAllItems();
        ikinciArac.removeAllItems();
        merkez.araclariListele().stream().sorted().forEach(a->{
            birinciArac.addItem(a.getAracId());
            ikinciArac.addItem(a.getAracId());
        });
        if(ikinciArac.getItemCount()>1){
            ikinciArac.setSelectedIndex(1);
        }
    }
    private DegerlemeServisi degerlemeOlustur(JComboBox<Long> secim)
    throws KayitBulunamadiException{
        Long id = (Long) secim.getSelectedItem();
        if(id==null || !merkez.aracVarMi(id)){
            throw new IllegalArgumentException("Araç seçiniz.");

        }
        return new DegerlemeServisi(merkez.aracAra(id),hasarServisi.hasarGecmisi(id));

    }
    private String para(BigDecimal tutar){
        return ParaFormatlayici.formatla(tutar);
    }
    private String ozet(DegerlemeServisi d)throws KayitBulunamadiException{
        Arac a = merkez.aracAra(d.getAracId());

        return a.getMarka() + " " + a.getModel()+"\nPiyasa Değeri: " +
                para(d.piyasaDegeri())+"\nKayıp oranı: %" +
                d.kayipOrani().movePointRight(2) +"\nDeğer kaybı: " +
                para(d.degerKaybi()) +"\nDüzeltilmiş değer: " +
                para(d.duzeltilmisDeger()) + "\nOnarım maliyeti: " +
                para(hasarServisi.guncelMaliyet(d.getAracId())) + "\nHasar sayısı: "+
                hasarServisi.hasarGecmisi(d.getAracId()).size();

    }
    private void hataGoster(Exception e){
        sonucAlani.setText("");
        JOptionPane.showMessageDialog(this,e.getMessage());
    }
    private void degerlemeGoster(){
        try {
            sonucAlani.setText(ozet(degerlemeOlustur(birinciArac))+
                    "\n\nSonuçlar tahminlere dayanmaktadır.");
        }
        catch (KayitBulunamadiException|IllegalArgumentException e){
            hataGoster(e);
        }
    }
    private void alimAnaliziGoster(){
        try {
            var d = degerlemeOlustur(birinciArac);
            var fiyat = new BigDecimal(fiyatAlani.getText().trim().
                    replace(",", "."));
            var analiz = new AlimAnalizi(d,fiyat,d.getAracId());
            sonucAlani.setText(ozet(d) +
                    "\nİstenilen fiyat: " + para(fiyat)+
                    "\nToplam maliyet: " + para(analiz.toplamAlimMaliyeti()) +
                    "\nEkonomik fark: " + para(analiz.maliyetFarki())+
                    "\nRisk: " + analiz.riskDurumu()+
                    "\n\nSonuçlar tahminlere dayanmaktadır." );
        }
        catch (KayitBulunamadiException|IllegalArgumentException e){
            hataGoster(e);
        }
    }
    private void acarlariKarsilastir(){
        try {
            var d1 = degerlemeOlustur(birinciArac);
            var d2 = degerlemeOlustur(ikinciArac);
            if(d1.getAracId() == d2.getAracId()){
                throw new IllegalArgumentException("İki farklı araç seçiniz.");
            }
            int fark = d1.kayipOrani().compareTo(d2.kayipOrani());
            String sonuc = fark == 0 ?"Kayıp oranları eşit.": fark < 0 ? "Birinci aracın kayıp oranı daha düşük."
                    : "İkinci aracın kayıp oranı daha düşük.";
            sonucAlani.setText(ozet(d1) + "\n" + ozet(d2)
            + "\n" + sonuc + "\nSonuçlar tahminlere dayanmaktadır.");
        } catch (KayitBulunamadiException | IllegalArgumentException e) {
            hataGoster(e);
        }
    }
}
