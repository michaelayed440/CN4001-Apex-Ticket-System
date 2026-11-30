import java.io.Console;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputHelper {
    private static Scanner scanner = new Scanner(System.in);

    public static String readLine(String prompt) {
        System.out.print(prompt);
        String text = scanner.nextLine();
        return text.trim();
    }

    public static String readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword(prompt);
            return new String(chars);
        }

        System.out.print(prompt);
        return scanner.nextLine();
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {

            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }


    public static int readQuantity(String prompt, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value < 0) {
                    System.out.println("Quantity cannot be negative.");
                } else if (value > max) {
                    System.out.println("Quantity cannot be more than " + max + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    public static double readAmount(String prompt, String what, double min, double max) {
        while (true) {
            String text = readLine(prompt);
            try {
                double value = Double.parseDouble(text);
                if (Double.isNaN(value)) {
                    System.out.println("Please enter a valid number.");
                } else if (value < 0) {
                    System.out.println(what + " cannot be negative.");
                } else if (value < min) {
                    System.out.println(what + " must be at least " + min + ".");
                } else if (value > max) {
                    System.out.println(what + " cannot be more than " + max + ".");
                } else {
                    return Ui.round2(value);
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number, for example 12.50.");
            }
        }
    }

    public static String readPlate(String prompt) {
        while (true) {
            String plate = readLine(prompt);
            plate = plate.toUpperCase();
            plate = plate.replace(" ", "");
            plate = plate.replace("-", "");
            if (plate.matches("[A-Z0-9]{2,10}")) {
                return plate;
            }
            System.out.println("License plate must be letters and numbers only (2 to 10 characters).");
        }
    }

    public static String readName(String prompt) {
        while (true) {
            String name = readLine(prompt);
            if (name.matches("[A-Za-z][A-Za-z .'-]{1,49}")) {
                return name;
            }
            System.out.println("Name must be 2 to 50 characters: letters, spaces, . ' or - only.");
        }
    }

    public static String readPhone(String prompt) {
        while (true) {
            String phone = readLine(prompt);
            phone = phone.replace(" ", "");
            phone = phone.replace("-", "");
            if (phone.matches("\\+?[0-9]{7,15}")) {
                return phone;
            }
            System.out.println("Phone number must have 7 to 15 digits (a leading + is allowed).");
        }
    }

    public static String readAddress(String prompt) {
        while (true) {
            String address = readLine(prompt);
            if (address.matches("[A-Za-z0-9 .,'#/-]{5,100}")) {
                return address;
            }
            System.out.println("Address must be 5 to 100 characters: letters, numbers, spaces and . , ' # / - only.");
        }
    }

    public static String readText(String prompt, int min, int max) {
        String pattern = "[A-Za-z0-9 .,'#/():&+-]{" + min + "," + max + "}";
        while (true) {
            String text = readLine(prompt);
            if (text.matches(pattern)) {
                return text;
            }
            System.out.println("Please enter " + min + " to " + max + " characters (letters, numbers, spaces and . , ' # / ( ) : & + - only).");
        }
    }

    public static String readUsername(String prompt) {
        while (true) {
            String username = readLine(prompt);
            if (username.matches("[A-Za-z][A-Za-z0-9_]{3,19}")) {
                return username;
            }
            System.out.println("Username must be 4 to 20 characters, start with a letter, and use only letters, numbers and _.");
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            String answer = readLine(prompt).toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please answer Y or N.");
        }
    }

    // Date as YYYY-MM-DD. Pressing Enter gives today's date.
    public static String readDateOrToday(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty()) {
                return LocalDate.now().toString();
            }
            try {
                return LocalDate.parse(text).toString();
            } catch (DateTimeParseException e) {
                System.out.println("Use the format YYYY-MM-DD (for example 2026-12-01), or press Enter for today.");
            }
        }
    }
}