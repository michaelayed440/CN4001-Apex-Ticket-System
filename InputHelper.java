import java.io.Console;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Scanner;
import java.util.function.UnaryOperator;

public class InputHelper {
    private static final Scanner SCANNER = new Scanner(System.in);

    private static void closed() {
        System.out.println("\nInput closed. Goodbye.");
        System.exit(0);
    }

    private static String readRaw(String prompt) {
        System.out.print(prompt);
        if (!SCANNER.hasNextLine()) closed();
        return SCANNER.nextLine();
    }

    public static String readLine(String prompt) {
        return readRaw(prompt).replaceAll("\\p{Cntrl}", "").trim();
    }

    public static String readPassword(String prompt) {
        Console console = System.console();
        if (console == null) return readRaw(prompt);
        char[] chars = console.readPassword(prompt);
        if (chars == null) closed();
        String password = new String(chars);
        Arrays.fill(chars, ' ');
        return password;
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt));
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    public static double readAmount(String prompt, String what, double min, double max) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(prompt));
                if (value >= min && value <= max) return Ui.round2(value);
                System.out.println(what + " must be between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number, for example 12.50.");
            }
        }
    }

    public static String readMatching(String prompt, UnaryOperator<String> fix, String regex, String error) {
        while (true) {
            String text = fix.apply(readLine(prompt));
            if (text.matches(regex)) return text;
            System.out.println(error);
        }
    }

    public static String readMatching(String prompt, String regex, String error) {
        return readMatching(prompt, s -> s, regex, error);
    }

    public static String readPlate(String prompt) {
        return readMatching(prompt, s -> s.toUpperCase().replace(" ", "").replace("-", ""), "[A-Z0-9]{2,10}",
                "License plate must be letters and numbers only (2 to 10 characters).");
    }

    public static String readName(String prompt) {
        return readMatching(prompt, "[A-Za-z][A-Za-z .'-]{1,49}",
                "Name must be 2 to 50 characters: letters, spaces, . ' or - only.");
    }

    public static String readPhone(String prompt) {
        return readMatching(prompt, s -> s.replace(" ", "").replace("-", ""), "\\+?[0-9]{7,15}",
                "Phone number must have 7 to 15 digits (a leading + is allowed).");
    }

    public static String readAddress(String prompt) {
        return readMatching(prompt, "[A-Za-z0-9 .,'#/-]{5,100}",
                "Address must be 5 to 100 characters: letters, numbers, spaces and . , ' # / - only.");
    }

    public static String readText(String prompt, int min, int max) {
        return readMatching(prompt, "[A-Za-z0-9 .,'#/():&+-]{" + min + "," + max + "}",
                "Please enter " + min + " to " + max + " characters (letters, numbers, spaces and . , ' # / ( ) : & + - only).");
    }

    public static String readUsername(String prompt) {
        return readMatching(prompt, "[A-Za-z][A-Za-z0-9_]{3,19}",
                "Username must be 4 to 20 characters, start with a letter, and use only letters, numbers and _.");
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            String answer = readLine(prompt).toLowerCase();
            if (answer.matches("y|yes")) return true;
            if (answer.matches("n|no")) return false;
            System.out.println("Please answer Y or N.");
        }
    }

    public static String readDateOrToday(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty()) return LocalDate.now().toString();
            try {
                return LocalDate.parse(text).toString();
            } catch (DateTimeParseException e) {
                System.out.println("Use the format YYYY-MM-DD (for example 2026-12-01), or press Enter for today.");
            }
        }
    }
}
