import java.util.ArrayList;
import java.util.Scanner;

public class InventoryService {
    private static final ArrayList<Part> stock = new ArrayList<>();
    private static final Scanner textInput = new Scanner(System.in);

    public static void main(String[] args) {
        int option = -1;
        while (option != 0) {
            System.out.println("\n1. View all parts\n2. Add a new part\n3. Update a quantity\n4. Update a price\n0. Quit");
            option = getWholeNumber("Pick an option: ");
            if (option == 1) showStock();
            else if (option == 2) addItem();
            else if (option == 3) updateQuantity();
            else if (option == 4) updatePrice();
            else if (option != 0) System.out.println("Please choose one of the options in the menu.");
        }
        System.out.println("See you next time!");
    }

    private static void showStock() {
        if (stock.isEmpty()) {
            System.out.println("There are no parts in the stock yet.");
            return;
        }
        for (int i = 0; i < stock.size(); i++) {
            Part part = stock.get(i);
            System.out.println((i + 1) + ". " + part.getName() + " | Quantity: " + part.getQuantity()
                    + " | Price: " + Ui.money(part.getPrice()));
        }
    }

    private static void addItem() {
        System.out.print("What is the part called? ");
        String name = textInput.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Please enter a name for the part.");
            return;
        }
        int quantity = getWholeNumber("How many do you have? ");
        double price = getPrice("What is the price? ");
        stock.add(new Part(name, quantity, price));
        System.out.println("The part was added.");
    }

    private static void updateQuantity() {
        Part part = selectItem();
        if (part != null) {
            part.setQuantity(getWholeNumber("What is the new quantity? "));
            System.out.println("The quantity was changed.");
        }
    }

    private static void updatePrice() {
        Part part = selectItem();
        if (part != null) {
            part.setPrice(getPrice("What is the new price? "));
            System.out.println("The price was changed.");
        }
    }

    private static Part selectItem() {
        showStock();
        if (stock.isEmpty()) return null;
        int number = getWholeNumber("Enter a part number, or 0 to go back: ");
        if (number == 0) return null;
        if (number < 1 || number > stock.size()) {
            System.out.println("That number does not match a part.");
            return null;
        }
        return stock.get(number - 1);
    }

    private static int getWholeNumber(String message) {
        System.out.print(message);
        int number = textInput.nextInt();
        textInput.nextLine();
        return number;
    }

    private static double getPrice(String message) {
        System.out.print(message);
        double number = textInput.nextDouble();
        textInput.nextLine();
        return number;
    }

    public static void inventoryMenu(User user) {
        throw new UnsupportedOperationException("Unimplemented method 'inventoryMenu'");
    }

    public static void listParts() {
        throw new UnsupportedOperationException("Unimplemented method 'listParts'");
    }
}