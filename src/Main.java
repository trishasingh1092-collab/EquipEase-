import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DataStore store = new DataStore();
        App app = new App(scanner, store);

        System.out.println("==================================");
        System.out.println("       WELCOME TO EQUIPEASE       ");
        System.out.println(" Equipment Lending Management System");
        System.out.println("==================================");

        app.start();
        scanner.close();
    }
}
