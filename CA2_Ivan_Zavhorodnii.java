import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.InputMismatchException;
import java.util.Scanner;
class CA2_Ivan_Zavhorodnii {
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        boolean isRunning = true;
        System.out.println("=== Decryption/Encryption file program ===");
        while(isRunning){
            try {
                printMenu();
                int choice = keyboard.nextInt();
                keyboard.nextLine();
                System.out.println("=== You chose: " + choice + " ===");
                switch (choice) {
                    case 1:
                        decryptFile(keyboard);
                        break;
                    case 2:
                        encryptFile(keyboard);
                        break;
                    case 3:
                        isRunning = false;
                        break;
                    default:
                        System.out.println("Error: please enter a valid number (1-3).");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: please enter a valid number (1-3).");
                keyboard.nextLine();
            } catch (Exception e) {
                System.out.println("Unexpected error occurred: ");
            }
            System.out.println();
        }
    }
    private static void printMenu() {
        System.out.println("==== Menu ====");
        System.out.println("1. Decrypt file");
        System.out.println("2. Encrypt file");
        System.out.println("3. Exit");
        System.out.println("Enter your choice (1-3): ");
        System.out.println("");
    }
    public static void decryptFile(Scanner keyboard) {
        System.out.println("Enter the path to the file you want to decrypt: ");
        String filePath = keyboard.nextLine();
        
    }
    public static void encryptFile(Scanner keyboard) {

    }

}