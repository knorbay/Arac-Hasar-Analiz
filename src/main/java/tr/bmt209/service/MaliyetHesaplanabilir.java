package tr.bmt209.service;

import java.math.BigDecimal;

//Hasar maliyetlerinin hesaplanması için ortak davranışları tanımlayan arayüz.
public interface MaliyetHesaplanabilir {

    //Floating pointte bilgi kaybı olmaması için BigDecimal kullandık.
    BigDecimal parcaTutari();

    BigDecimal iscilikTutari();

    BigDecimal toplamMaliyet();
}
