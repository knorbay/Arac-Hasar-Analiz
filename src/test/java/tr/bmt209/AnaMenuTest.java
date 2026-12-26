
package tr.bmt209;

import org.junit.jupiter.api.Test;
import tr.bmt209.app.AnaMenu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class AnaMenuTest {

    @Test
    void hataliGirisVeCikisTesti() {

        String girdiler = "abc\n99\n3\n9\n0\n0\n";

        ByteArrayOutputStream cikti =
                new ByteArrayOutputStream();

        PrintStream eskiCikti = System.out;

        try (Scanner scanner = new Scanner(girdiler)) {

            System.setOut(new PrintStream(
                    cikti, true, StandardCharsets.UTF_8
            ));

            AnaMenu menu = new AnaMenu(scanner);

            assertDoesNotThrow(menu::baslat);

            String sonuc = cikti.toString(
                    StandardCharsets.UTF_8
            );

            assertTrue(sonuc.contains(
                    "Lütfen bir sayı giriniz."
            ));

            assertTrue(sonuc.contains(
                    "Geçersiz menü seçimi."
            ));

            assertTrue(sonuc.contains(
                    "0 ile 2 arasında bir sayı giriniz."
            ));

            assertTrue(sonuc.contains(
                    "Program kapatılıyor."
            ));

        } finally {
            System.setOut(eskiCikti);
        }
    }
}
