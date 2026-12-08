import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TicketService {

    public static void createTicket(User staff) {
        Ui.title("Create a new repair ticket");
        String plate = InputHelper.readPlate("License plate: ");
        String name = InputHelper.readName("Customer name: ");
        String phone = InputHelper.readPhone("Customer phone: ");
        String address = InputHelper.readAddress("Customer address: ");

        System.out.println("Service requested:");
        for (int i = 0; i < Ticket.SERVICE_TYPES.length; i++) System.out.println("  " + (i + 1) + ". " + Ticket.SERVICE_TYPES[i]);
        int type = InputHelper.readInt("Service type (1-" + Ticket.SERVICE_TYPES.length + "): ", 1, Ticket.SERVICE_TYPES.length) - 1;
        String details = InputHelper.readText("Describe the problem or work requested: ", 3, 200);

        System.out.println("\nPlate: " + plate + " | Customer: " + name + " | Service: " + Ticket.SERVICE_TYPES[type]);
        if (!InputHelper.readYesNo("Save this ticket? (Y/N): ")) {
            System.out.println("Ticket cancelled.");
            return;
        }

        Ticket ticket = new Ticket(DataStore.nextTicketId(), plate, name, phone, address, type, details,
                Ticket.WAITING, staff.getUsername(), DataStore.now());
        DataStore.tickets.add(ticket);
        DataStore.saveTickets();
        DataStore.audit(staff.getUsername(), "TICKET_CREATED", "#" + ticket.getId() + " plate " + plate);
        System.out.println("Ticket #" + ticket.getId() + " created. Status: " + Ticket.WAITING);
    }

    public static void updateStatus(User staff) {
        Ui.title("Update ticket status");
        if (!showActiveTickets()) return;

        Ticket ticket = null;
        while (ticket == null) {
            int id = InputHelper.readInt("Ticket ID (0 to cancel): ", 0, 9999999);
            if (id == 0) return;
            int index = findTicketIndex(id);
            if (index < 0) System.out.println("That ticket ID is not in the system.");
            else if (!DataStore.tickets.get(index).isActive()) System.out.println("Ticket #" + id + " is already completed, so it cannot be changed.");
            else ticket = DataStore.tickets.get(index);
        }

        System.out.println("Ticket #" + ticket.getId() + " is currently: " + ticket.getStatus());
        String[] statuses = {Ticket.WAITING, Ticket.IN_PROGRESS, Ticket.READY};
        for (int i = 0; i < statuses.length; i++) System.out.println((i + 1) + ". " + statuses[i]);
        System.out.println("0. Cancel");
        int choice = InputHelper.readInt("New status: ", 0, 3);
        if (choice == 0) return;
        String newStatus = statuses[choice - 1];

        if (newStatus.equals(ticket.getStatus())) {
            System.out.println("The ticket already has that status.");
        } else if (newStatus.equals(Ticket.READY)) {
            completeTicket(ticket, staff);
        } else {
            String old = ticket.getStatus();
            ticket.setStatus(newStatus);
            DataStore.saveTickets();
            DataStore.audit(staff.getUsername(), "STATUS_CHANGED", "#" + ticket.getId() + " " + old + " -> " + newStatus);
            System.out.println("Ticket #" + ticket.getId() + " is now: " + newStatus);
        }
    }

    private static void completeTicket(Ticket ticket, User staff) {
        System.out.println("\nCompleting ticket #" + ticket.getId() + " (" + ticket.getServiceLabel() + ").");
        double rate = DataStore.labourRates[ticket.getServiceType()];
        double hours = InputHelper.readAmount("Labour hours worked (0 to 100): ", "Hours", 0, 100);
        double labourCost = Ui.round2(hours * rate);

        Map<Part, Integer> used = new LinkedHashMap<>();
        List<String> items = new ArrayList<>();
        double partsCost = 0;

        boolean more = InputHelper.readYesNo("Were spare parts used? (Y/N): ");
        while (more) {
            List<Part> available = DataStore.parts.stream().filter(p -> p.getQuantity() > 0).collect(Collectors.toList());
            if (available.isEmpty()) {
                System.out.println("No parts are left in stock.");
                break;
            }
            for (int i = 0; i < available.size(); i++) {
                Part p = available.get(i);
                System.out.printf("  %d. %-28s in stock: %d  price: %s%n", i + 1, p.getName(), p.getQuantity(), Ui.money(p.getUnitPrice()));
            }
            Part part = available.get(InputHelper.readInt("Part number: ", 1, available.size()) - 1);
            int quantity = InputHelper.readInt("Quantity used (1 to " + part.getQuantity() + "): ", 1, part.getQuantity());

            part.setQuantity(part.getQuantity() - quantity);
            used.merge(part, quantity, Integer::sum);
            partsCost += quantity * part.getUnitPrice();
            items.add(part.getName() + " x" + quantity);
            more = InputHelper.readYesNo("Add another part? (Y/N): ");
        }
        partsCost = Ui.round2(partsCost);
        String summary = String.join(", ", items);
        double total = Ui.round2(labourCost + partsCost);

        System.out.println("\nLabour: " + hours + " h x " + Ui.money(rate) + " = " + Ui.money(labourCost));
        System.out.println("Parts : " + (summary.isEmpty() ? "none" : summary) + " = " + Ui.money(partsCost));
        System.out.println("TOTAL : " + Ui.money(total));
        if (!InputHelper.readYesNo("Mark as Ready to pick up and record this payment? This cannot be undone. (Y/N): ")) {
            used.forEach((p, q) -> p.setQuantity(p.getQuantity() + q));
            System.out.println("Cancelled. Nothing was changed.");
            return;
        }

        ticket.complete(hours, labourCost, partsCost, summary);
        DataStore.money.add(new MoneyEntry(DataStore.today(), ticket.getId(), ticket.getTotal(), staff.getUsername()));
        DataStore.saveTickets();
        DataStore.saveParts();
        DataStore.saveMoney();
        DataStore.audit(staff.getUsername(), "TICKET_COMPLETED", "#" + ticket.getId() + " total " + Ui.money(ticket.getTotal()));
        System.out.println("Ticket #" + ticket.getId() + " is now: " + Ticket.READY);
        for (Part p : used.keySet()) {
            if (p.getQuantity() == 0) System.out.println("Note: " + p.getName() + " is now OUT OF STOCK.");
            else if (p.getQuantity() <= DataStore.LOW_STOCK) System.out.println("Note: " + p.getName() + " is low on stock (" + p.getQuantity() + " left).");
        }
    }

    public static int findTicketIndex(int id) {
        return binarySearch(DataStore.tickets, id, 0, DataStore.tickets.size() - 1);
    }

    private static int binarySearch(List<Ticket> list, int id, int low, int high) {
        if (low > high) return -1;
        int middle = (low + high) / 2;
        int middleId = list.get(middle).getId();
        if (middleId == id) return middle;
        return id < middleId ? binarySearch(list, id, low, middle - 1) : binarySearch(list, id, middle + 1, high);
    }

    public static boolean showActiveTickets() {
        Ui.title("Active tickets");
        List<Ticket> active = DataStore.tickets.stream().filter(Ticket::isActive).collect(Collectors.toList());
        if (active.isEmpty()) {
            System.out.println("There are no active tickets.");
            return false;
        }
        printTable(active);
        return true;
    }

    public static void searchHistory(User viewer) {
        Ui.title("Search vehicle history");
        String plate = InputHelper.readPlate("License plate: ");
        List<Ticket> found = DataStore.tickets.stream().filter(t -> t.getPlate().equals(plate)).collect(Collectors.toList());
        if (found.isEmpty()) {
            System.out.println("No tickets found for plate " + plate + ".");
            return;
        }
        printTable(found);
        while (true) {
            int id = InputHelper.readInt("Ticket ID to see its details (0 to go back): ", 0, 9999999);
            if (id == 0) return;
            Ticket chosen = found.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
            if (chosen == null) System.out.println("That ticket is not in this list.");
            else printDetails(chosen, viewer);
        }
    }

    public static void showCustomerTickets(User customer, boolean onlyActive) {
        Ui.title(onlyActive ? "My vehicle status" : "My service history");
        List<Ticket> mine = DataStore.tickets.stream()
                .filter(t -> customer.ownsPlate(t.getPlate()) && (!onlyActive || t.isActive())).collect(Collectors.toList());
        if (mine.isEmpty())
            System.out.println(onlyActive ? "You have no vehicles being worked on right now." : "No tickets were found for your vehicles.");
        for (Ticket t : mine) printDetails(t, customer);
    }

    private static void printTable(List<Ticket> list) {
        row("ID", "Plate", "Service", "Status", "Created");
        for (Ticket t : list) row(t.getId(), t.getPlate(), t.getServiceLabel(), t.getStatus(), t.getCreatedOn());
    }

    private static void row(Object... cols) {
        System.out.printf("%-6s %-10s %-20s %-18s %s%n", cols);
    }

    private static void printDetails(Ticket t, User viewer) {
        System.out.println("-----------------------------------------");
        System.out.println("Ticket #" + t.getId());
        System.out.println("License plate : " + t.getPlate());
        System.out.println("Service       : " + t.getServiceLabel() + " - " + t.getDetails());
        System.out.println("Status        : " + t.getStatus());
        System.out.println("Created       : " + t.getCreatedOn());
        if (!viewer.getRole().equals(User.CUSTOMER)) {
            System.out.println("Customer      : " + t.getCustomerName());
            System.out.println("Phone         : " + t.getPhone());
            System.out.println("Created by    : " + t.getCreatedBy());
            if (viewer.getRole().equals(User.ADMIN)) System.out.println("Address       : " + t.getAddress());
        }
        if (!t.isActive()) {
            System.out.println("Labour        : " + t.getLabourHours() + " h = " + Ui.money(t.getLabourCost()));
            System.out.println("Parts         : " + t.getPartsSummary() + " = " + Ui.money(t.getPartsCost()));
            System.out.println("TOTAL         : " + Ui.money(t.getTotal()));
        }
        System.out.println("-----------------------------------------");
    }
}
