public class InventoryService {

    public static void listParts() {
        Ui.title("Spare parts in stock");
        if (DataStore.parts.isEmpty()) {
            System.out.println("No spare parts have been added yet.");
            return;
        }
        System.out.printf("%-4s %-30s %9s %12s%n", "No.", "Part", "In stock", "Unit price");
        for (int i = 0; i < DataStore.parts.size(); i++) {
            Part p = DataStore.parts.get(i);
            String flag = p.getQuantity() == 0 ? "  <-- OUT OF STOCK"
                    : p.getQuantity() <= DataStore.LOW_STOCK ? "  <-- low stock" : "";
            System.out.printf("%-4s %-30s %9s %12s%s%n", i + 1, p.getName(), p.getQuantity(),
                    Ui.money(p.getUnitPrice()), flag);
        }
    }

    public static void inventoryMenu(User admin) {
        while (true) {
            listParts();
            System.out.println("\n1. Add a new spare part\n2. Change stock quantity of a part\n3. Change price of a part\n0. Back");
            switch (InputHelper.readInt("Choose an option: ", 0, 3)) {
                case 1: addPart(admin); break;
                case 2: changeQuantity(admin); break;
                case 3: changePrice(admin); break;
                default: return;
            }
        }
    }

    private static void addPart(User admin) {
        String name = InputHelper.readMatching("Spare part name: ", "[A-Za-z0-9][A-Za-z0-9 .()/-]{1,39}",
                "Part name must be 2 to 40 characters: letters, numbers, spaces and . ( ) / - only.");
        if (DataStore.parts.stream().anyMatch(p -> p.getName().equalsIgnoreCase(name))) {
            System.out.println("A part with that name already exists. Use the change options instead.");
            return;
        }
        int quantity = InputHelper.readInt("Quantity in stock: ", 0, 100000);
        double price = InputHelper.readAmount("Price per unit: ", "Price", 0, 100000);
        DataStore.parts.add(new Part(name, quantity, price));
        DataStore.saveParts();
        DataStore.audit(admin.getUsername(), "PART_ADDED", name + " qty=" + quantity + " price=" + Ui.money(price));
        System.out.println("Part added.");
    }

    private static void changeQuantity(User admin) {
        Part p = choosePart();
        if (p == null) return;
        int old = p.getQuantity();
        p.setQuantity(InputHelper.readInt("New quantity in stock: ", 0, 100000));
        DataStore.saveParts();
        DataStore.audit(admin.getUsername(), "STOCK_CHANGED", p.getName() + " " + old + " -> " + p.getQuantity());
        System.out.println("Stock updated.");
    }

    private static void changePrice(User admin) {
        Part p = choosePart();
        if (p == null) return;
        double old = p.getUnitPrice();
        p.setUnitPrice(InputHelper.readAmount("New price per unit: ", "Price", 0, 100000));
        DataStore.saveParts();
        DataStore.audit(admin.getUsername(), "PRICE_CHANGED", p.getName() + " " + Ui.money(old) + " -> " + Ui.money(p.getUnitPrice()));
        System.out.println("Price updated.");
    }

    private static Part choosePart() {
        if (DataStore.parts.isEmpty()) {
            System.out.println("There are no spare parts yet.");
            return null;
        }
        int number = InputHelper.readInt("Part number (0 to cancel): ", 0, DataStore.parts.size());
        return number == 0 ? null : DataStore.parts.get(number - 1);
    }
}
