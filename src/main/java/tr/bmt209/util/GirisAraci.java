package tr.bmt209.util;

import java.util.Scanner;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Konsoldan alınan verileri kontrol eder.
public class GirisAraci {

    private final Scanner scanner;

    public GirisAraci(Scanner scanner) {
        this.scanner = scanner;
    }

    public String metinOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String metin = scanner.nextLine().trim();

            if (!metin.isEmpty()) {
                return metin;
            }

            System.out.println("Bu alan boş bırakılamaz.");
        }
    }

    public int tamSayiOku(String mesaj, int min, int max) {
        while (true) {
            try {
                int sayi = Integer.parseInt(metinOku(mesaj));

                if (sayi >= min && sayi <= max) {
                    return sayi;
                }

                System.out.println(
                        min + " ile " + max + " arasında bir sayı giriniz."
                );

            } catch (NumberFormatException e) {
                System.out.println("Geçerli bir tam sayı giriniz.");
            }
        }
    }

    public long idOku(String mesaj) {
        while (true) {
            try {
                long id = Long.parseLong(metinOku(mesaj));

                if (id > 0) {
                    return id;
                }

                System.out.println("ID pozitif olmalıdır.");

            } catch (NumberFormatException e) {
                System.out.println("Geçersiz ID.");
            }
        }
    }

    // Ondalık sayı girişlerinde virgül ve nokta kullanımını destekler.
    public BigDecimal ondalikOku(String mesaj) {
        while (true) {
            try {
                BigDecimal deger = new BigDecimal(
                        metinOku(mesaj).replace(",", ".")
                );

                if (deger.signum() >= 0) {
                    return deger;
                }

                System.out.println("Değer negatif olamaz.");

            } catch (NumberFormatException e) {
                System.out.println("Geçerli bir sayı giriniz.");
            }
        }
    }

    // Hasar ve ekspertiz kayıtlarında gelecekteki tarihlerin kullanılmasını engeller.
    public LocalDate tarihOku(String mesaj) {
        while (true) {
            try {
                LocalDate tarih = TarihAraci.tariheCevir(
                        metinOku(mesaj)
                );

                if (!TarihAraci.gelecekteMi(tarih)) {
                    return tarih;
                }

                System.out.println("Tarih gelecekte olamaz.");

            } catch (DateTimeParseException e) {
                System.out.println("Tarihi GG.AA.YYYY biçiminde giriniz.");
            }
        }
    }

    public boolean evetMi(String mesaj) {
        while (true) {
            String cevap = metinOku(mesaj);

            if (cevap.equalsIgnoreCase("E")) {
                return true;
            }

            if (cevap.equalsIgnoreCase("H")) {
                return false;
            }

            System.out.println("E veya H giriniz.");
        }
    }
}
