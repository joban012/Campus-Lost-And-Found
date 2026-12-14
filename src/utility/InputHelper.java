package menu;

import java.util.Scanner;

public class InputHelper {

    private final Scanner scanner;

    public InputHelper() {
        scanner = new Scanner(System.in);
    }

    public String readString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public String readNonEmptyString(String message) {
        String input;

        do {
            input = readString(message);

            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Try again.");
            }

        } while (input.isEmpty());

        return input;
    }

    public String readOptionalString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readString(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public int readIntInRange(String message, int min, int max) {
        int choice;

        do {
            choice = readInt(message);

            if (choice < min || choice > max) {
                System.out.println("Please enter a number between " + min + " and " + max);
            }

        } while (choice < min || choice > max);

        return choice;
    }

    public void close() {
        scanner.close();
    }
}