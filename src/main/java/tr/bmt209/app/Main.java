package tr.bmt209.app;

import java.util.Scanner;

// Programın başlangıç noktası.
public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {
            AnaMenu menu = new AnaMenu(scanner);
            menu.baslat();
        }
    }
}
