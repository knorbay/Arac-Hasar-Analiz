package tr.bmt209.util;

import tr.bmt209.model.*;
import tr.bmt209.model.hasar.*;
//Araç,hasar ve ekspertiz nesnelerinin kopyalarını oluşturur
//Kayıt işlemlerinin mevcut nesneden bağımsız olmasını sağlar
public final class KayitKopyalayici {
    private KayitKopyalayici() {}

    public static Arac aracKopyala(Arac arac) {
        //Araç türünü ve bilgilerini koruyarak bağımsız bir nesnesini oluşturur
        return switch (arac) {
            case IctenYanmaliOtomobil a -> new IctenYanmaliOtomobil(
                    a.getAracId(), a.getMarka(), a.getModel(), a.getModelYili(),
                    a.getKilometre(), a.getPiyasaDegeri(), a.getKapiSayisi(),
                    a.getKoltukSayisi(), a.getKasaTipi(), a.isOtomatikVites(),
                    a.getMotorHacmi(), a.getMotorGucu(), a.getYakitTuketimi(),
                    a.getDepoKapasitesi(), a.getYakitTipi()
            );
            case ElektrikliOtomobil a -> new ElektrikliOtomobil(
                    a.getAracId(), a.getMarka(), a.getModel(), a.getModelYili(),
                    a.getKilometre(), a.getPiyasaDegeri(), a.getKapiSayisi(),
                    a.getKoltukSayisi(), a.getKasaTipi(), a.isOtomatikVites(),
                    a.getBataryaKapasitesi(), a.getBataryaSagligi(),
                    a.getEnerjiTuketimi(), a.isHizliSarjDestegi());
            case SuvAraziAraci a -> new SuvAraziAraci(
                    a.getAracId(), a.getMarka(), a.getModel(), a.getModelYili(),
                    a.getKilometre(), a.getPiyasaDegeri(), a.isDortCeker(),
                    a.getYerdenYukseklik(), a.getBagajHacmi(), a.getYakitTipi());
            default -> throw new IllegalArgumentException("Bilinmeyen araç türü");
        };
    }
        public static Hasar hasarKopyala(Hasar hasar){
        //Hasar türünü bilgilerini koruyarak kopyalar
            Hasar kopya = switch (hasar)
            {
                case BoyaHasari h -> new BoyaHasari(h.getKayitId(),
                        h.getAracId(),h.getParca(),h.getDurum(),h.getTarih(),
                        h.getBoyaMalzemeTutari(),h.getIscilikSaati(),
                        h.getSaatlikIscilikUcreti());
                case ParcaDegisimi h -> new ParcaDegisimi(h.getKayitId(),
                        h.getAracId(),h.getParca(),h.getDurum(),h.getTarih(),
                        h.getBoyaMalzemeTutari(),h.getIscilikSaati(),
                        h.getSaatlikIscilikUcreti(),h.getYeniParcaBedeli());
                case MekanikHasar h -> new MekanikHasar(h.getKayitId(),
                        h.getAracId(),h.getParca(),h.getDurum(),h.getTarih(),
                        h.getParcaBedeli(),h.getSarfMalzemeTutari(),h.getIscilikSaati(),
                        h.getSaatlikIscilikUcreti());
                case YapisalHasar h -> new YapisalHasar(h.getKayitId(),
                        h.getAracId(),h.getParca(),h.getDurum(),h.getTarih(),
                        h.getOnarimMalzemeTutari(),h.getOlcumTutari(),
                        h.getIscilikSaati(),h.getSaatlikIscilikUcreti(),
                        h.isSasiHasari());
                default -> throw new IllegalArgumentException("Bilinmeyen hasar türü");
            };
            kopya.setOdendi(hasar.isOdendi());
            return kopya;
        }
        public static Ekspertiz ekspertizKopyala(Ekspertiz e){
        //Adı üstünde ekspertizin bağımsız bir kopyasını oluşturur
        return new Ekspertiz(e.getKayitId(),e.getAracId(),
                e.getTarih(),e.getUzmanAdi(),e.getSonuc());
        }

}
