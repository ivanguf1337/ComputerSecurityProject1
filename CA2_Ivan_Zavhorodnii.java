
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

class CA2_Ivan_Zavhorodnii {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("AES File Encrypt / Decrypt");

        while (running) {

            System.out.println("\n1 - Decrypt a file");
            System.out.println("2 - Encrypt a file");
            System.out.println("3 - Exit");
            System.out.print("Enter option 1-3: ");

            String input = scanner.nextLine();

            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    doDecrypt(scanner);
                    break;

                case 2:
                    doEncrypt(scanner);
                    break;

                case 3:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Bye!");
        scanner.close();
    }

    static void doEncrypt(Scanner scanner) {

        System.out.print("Enter file path: ");
        String path = scanner.nextLine().trim().replace("\"", "");

        String content = readWholeFile(path);

        if (content == null) {
            return;
        }

        if (content.isEmpty()) {
            System.out.println("The file is empty.");
            return;
        }

        try {

            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(128);

            SecretKey key = keyGen.generateKey();

            byte[] iv = new byte[16];
            Random random = new Random();
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));

            byte[] encrypted = cipher.doFinal(content.getBytes("UTF-8"));

            byte[] result = new byte[iv.length + encrypted.length];

            for (int i = 0; i < iv.length; i++) {
                result[i] = iv[i];
            }

            for (int i = 0; i < encrypted.length; i++) {
                result[i + 16] = encrypted[i];
            }

            String finalText = Base64.getEncoder().encodeToString(result);
            String keyText = Base64.getEncoder().encodeToString(key.getEncoded());

            String newPath = makeNewFileName(path, "_encrypted");

            saveToFile(newPath, finalText);

            System.out.println("File encrypted successfully!");
            System.out.println("Saved to: " + newPath);
            System.out.println("Your key: " + keyText);
            System.out.println("Keep your key safe!");

        } catch (Exception e) {
            System.out.println("Encryption error: " + e.getMessage());
        }
    }

    static void doDecrypt(Scanner scanner) {

        System.out.print("Enter file path: ");
        String path = scanner.nextLine().trim().replace("\"", "");

        String content = readWholeFile(path);

        if (content == null) {
            return;
        }

        if (content.isEmpty()) {
            System.out.println("The file is empty.");
            return;
        }

        SecretKey key = null;

        while (key == null) {

            System.out.print("Enter your key: ");
            String keyText = scanner.nextLine().trim();

            try {
                byte[] keyBytes = Base64.getDecoder().decode(keyText);

                if (keyBytes.length == 16) {
                    key = new SecretKeySpec(keyBytes, "AES");
                } else {
                    System.out.println("Key must be 16 bytes.");
                }

            } catch (IllegalArgumentException e) {
                System.out.println("Invalid key. Try again.");
            }
        }

        try {

            byte[] data = Base64.getDecoder().decode(content.trim());

            if (data.length <= 16) {
                System.out.println("Invalid encrypted file.");
                return;
            }

            byte[] iv = new byte[16];

            for (int i = 0; i < 16; i++) {
                iv[i] = data[i];
            }

            int length = data.length - 16;
            byte[] encrypted = new byte[length];

            for (int i = 0; i < length; i++) {
                encrypted[i] = data[i + 16];
            }

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));

            byte[] decrypted = cipher.doFinal(encrypted);

            String text = new String(decrypted, "UTF-8");

            String newPath = makeNewFileName(path, "_decrypted");

            saveToFile(newPath, text);

            System.out.println("File decrypted successfully!");
            System.out.println("Saved to: " + newPath);

        } catch (Exception e) {
            System.out.println("Could not decrypt the file.");
            System.out.println("Check your key or encrypted file.");
        }
    }

    static String readWholeFile(String path) {

        String content = "";

        try {

            File file = new File(path);
            Scanner reader = new Scanner(file, "UTF-8");

            while (reader.hasNextLine()) {

                content = content + reader.nextLine();

                if (reader.hasNextLine()) {
                    content = content + "\n";
                }
            }

            reader.close();

        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + path);
            return null;

        } catch (Exception e) {
            System.out.println("Error reading file.");
            return null;
        }

        return content;
    }

    static void saveToFile(String path, String text) {

        try {

            FileWriter writer = new FileWriter(path);

            writer.write(text);
            writer.close();

        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    static String makeNewFileName(String oldPath, String extra) {

        int dot = oldPath.lastIndexOf(".");

        if (dot > 0) {

            String name = oldPath.substring(0, dot);
            String extension = oldPath.substring(dot);

            return name + extra + extension;

        } else {
            return oldPath + extra;
        }
    }
}
