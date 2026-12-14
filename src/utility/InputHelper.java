package utility;

import java.util.Scanner;

public class InputHelper {
    private final Scanner scanner = new Scanner(System.in);

    public String getString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public int getInt(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public int readIntInRange(String message, int min, int max) {
        while (true) {
            int value = getInt(message);
            if (value >= min && value <= max) return value;
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    public String readNonEmptyString(String message) {
        while (true) {
            String value = getString(message);
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    public String readOptionalString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}
