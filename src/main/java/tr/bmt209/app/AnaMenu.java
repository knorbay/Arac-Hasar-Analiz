package tr.bmt209.app;

import java.util.Scanner;
import java.util.NoSuchElementException;

// Ana menüyü ve kullanıcı seçimlerini yönetir.
public class AnaMenu {

    private final Scanner scanner;
    private final AracMenusu aracMenusu;
    private final HasarMenusu hasarMenusu;
    private final EkspertizMenusu ekspertizMenusu;
    private final RaporMenusu raporMenusu;

    // Ana menüyü ve alt menüleri başlatır.
    public AnaMenu(Scanner scanner) {
        this.scanner = scanner;
        this.aracMenusu = new AracMenusu(scanner);
        this.hasarMenusu = new HasarMenusu(scanner);
        this.ekspertizMenusu = new EkspertizMenusu(scanner);
        this.raporMenusu = new RaporMenusu(scanner);
    }

    // Kullanıcı çıkış yapana kadar menüyü gösterir.
    public void baslat() {

        int secim = -1;

        do {
            menuGoster();

            if (!scanner.hasNextLine()) {
                break;
            }

            try {
                secim = Integer.parseInt(
                        scanner.nextLine().trim()
                );

                switch (secim) {
                    case 1 -> aracMenusu.aracEkleGuncelle();
                    case 2 -> aracMenusu.aracListele();
                    case 3 -> hasarMenusu.hasarIslemleri();
                    case 4 -> hasarMenusu.parcaIslemleri();
                    case 5 -> hasarMenusu.maliyetGoster();
                    case 6 -> aracMenusu.degerKaybiHesapla();
                    case 7 -> ekspertizMenusu.ekspertizIslemleri();
                    case 8 -> aracMenusu.alimAnaliziYap();
                    case 9 -> aracMenusu.aracKarsilastir();
                    case 10 -> raporMenusu.raporIslemleri();

                    case 0 -> System.out.println(
                            "Program kapatılıyor."
                    );

                    default -> System.out.println(
                            "Geçersiz menü seçimi."
                    );
                }


            } catch (NumberFormatException e) {
                System.out.println("Lütfen bir sayı giriniz.");

            } catch (NoSuchElementException e) {
                System.out.println("Giriş sonlandırıldı. Program kapatılıyor.");
                break;
            }

        } while (secim != 0);
    }

    // Menü seçeneklerini ekrana yazdırır.
    private void menuGoster() {

        System.out.println();
        System.out.println("================================");
        System.out.println("      ARAÇ HASAR ANALİZİ");
        System.out.println("================================");
        System.out.println("1. Araç ekle / güncelle");
        System.out.println("2. Araç listele ve sırala");
        System.out.println("3. Hasar kaydı ve geçmişi");
        System.out.println("4. Hasarlı parça ve hasar türü");
        System.out.println("5. Onarım ve değişim maliyetleri");
        System.out.println("6. Değer kaybı hesaplama");
        System.out.println("7. Ekspertiz işlemleri");
        System.out.println("8. Alım öncesi analiz");
        System.out.println("9. Araç karşılaştırma");
        System.out.println("10. Rapor işlemleri");
        System.out.println("0. Çıkış");
        System.out.println("================================");
        System.out.print("Seçiminiz: ");
    }
}
