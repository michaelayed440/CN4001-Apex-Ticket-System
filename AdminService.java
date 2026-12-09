import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class AdminService {

    public static void labourRatesMenu(User admin) {
        Ui.title("Labour rates (per hour)");
        for (int i = 0; i < Ticket.SERVICE_TYPES.length; i++)
            System.out.printf("%d. %-20s %s%n", i + 1, Ticket.SERVICE_TYPES[i], Ui.money(DataStore.labourRates[i]));
        int choice = InputHelper.readInt("Rate to change (1-" + Ticket.SERVICE_TYPES.length + ", or 0 to go back): ",
                0, Ticket.SERVICE_TYPES.length);
        if (choice == 0) return;
        double old = DataStore.labourRates[choice - 1];
        double rate = InputHelper.readAmount("New hourly rate: ", "Rate", 0.01, 10000);
        DataStore.labourRates[choice - 1] = rate;
        DataStore.saveRates();
        DataStore.audit(admin.getUsername(), "LABOUR_RATE_CHANGED",
                Ticket.SERVICE_TYPES[choice - 1] + " " + Ui.money(old) + " -> " + Ui.money(rate));
        System.out.println("Labour rate updated.");
    }

    public static void moneyLogMenu() {
        while (true) {
            Ui.title("Daily money logs");
            System.out.println("1. Today's log\n2. Log for another date\n3. Summary of all days\n0. Back");
            switch (InputHelper.readInt("Choose an option: ", 0, 3)) {
                case 1: showDay(DataStore.today()); break;
                case 2: showDay(InputHelper.readDateOrToday("Date (YYYY-MM-DD, Enter for today): ")); break;
                case 3: showSummary(); break;
                default: return;
            }
        }
    }

    private static void showDay(String date) {
        List<MoneyEntry> day = entriesFor(date);
        if (day.isEmpty()) {
            System.out.println("No payments were recorded on " + date + ".");
            return;
        }
        System.out.println("Payments on " + date + ":");
        for (MoneyEntry m : day)
            System.out.printf("  Ticket #%-6s %12s   recorded by %s%n", m.getTicketId(), Ui.money(m.getAmount()), m.getRecordedBy());
        System.out.println("TOTAL for " + date + ": " + Ui.money(Ui.round2(sumAmounts(day, 0))));
    }

    private static void showSummary() {
        TreeSet<String> dates = DataStore.money.stream().map(MoneyEntry::getDate).collect(Collectors.toCollection(TreeSet::new));
        if (dates.isEmpty()) {
            System.out.println("No payments have been recorded yet.");
            return;
        }
        double grandTotal = 0;
        for (String date : dates) {
            List<MoneyEntry> day = entriesFor(date);
            double dayTotal = Ui.round2(sumAmounts(day, 0));
            grandTotal += dayTotal;
            System.out.printf("  %s   %3s payment(s)   %12s%n", date, day.size(), Ui.money(dayTotal));
        }
        System.out.println("ALL DAYS: " + Ui.money(Ui.round2(grandTotal)));
    }

    private static List<MoneyEntry> entriesFor(String date) {
        return DataStore.money.stream().filter(m -> m.getDate().equals(date)).collect(Collectors.toList());
    }

    public static double sumAmounts(List<MoneyEntry> list, int index) {
        if (index >= list.size()) return 0;
        return list.get(index).getAmount() + sumAmounts(list, index + 1);
    }

    public static void userManagementMenu(User admin) {
        while (true) {
            Ui.title("User management");
            System.out.println("1. List users\n2. Create a user (mechanic, customer or manager)\n3. Reset a password / unlock an account\n0. Back");
            switch (InputHelper.readInt("Choose an option: ", 0, 3)) {
                case 1: listUsers(); break;
                case 2: createUser(admin); break;
                case 3: resetPassword(admin); break;
                default: return;
            }
        }
    }

    private static void listUsers() {
        System.out.printf("%-4s %-20s %-24s %s%n", "No.", "Username", "Role", "Status");
        for (int i = 0; i < DataStore.users.size(); i++) {
            User u = DataStore.users.get(i);
            String status = u.isLocked() ? "LOCKED" : u.isMustChangePassword() ? "must change password" : "active";
            String extra = u.getRole().equals(User.CUSTOMER) ? "  plates: " + u.getPlates() : "";
            System.out.printf("%-4s %-20s %-24s %s%s%n", i + 1, u.getUsername(), u.roleLabel(), status, extra);
        }
    }

    private static void createUser(User admin) {
        String username = InputHelper.readUsername("New username: ");
        if (AuthService.findUser(username) != null) {
            System.out.println("That username is already taken.");
            return;
        }
        System.out.println("1. Mechanic / Front Desk\n2. Customer\n3. Workshop Manager");
        String role = new String[] {User.STAFF, User.CUSTOMER, User.ADMIN}[InputHelper.readInt("Role: ", 1, 3) - 1];

        String plates = "";
        if (role.equals(User.CUSTOMER)) {
            do {
                String plate = InputHelper.readPlate("Customer's license plate: ");
                if (!plates.contains(plate)) plates += (plates.isEmpty() ? "" : ",") + plate;
            } while (InputHelper.readYesNo("Add another vehicle for this customer? (Y/N): "));
        }

        System.out.println("Set a temporary password. The user must change it at the first login.");
        DataStore.users.add(AuthService.newUser(username, role, AuthService.readNewPassword(username), plates, true));
        DataStore.saveUsers();
        DataStore.audit(admin.getUsername(), "USER_CREATED", username + " as " + role);
        System.out.println("User '" + username + "' created.");
    }

    private static void resetPassword(User admin) {
        listUsers();
        int number = InputHelper.readInt("User number (0 to cancel): ", 0, DataStore.users.size());
        if (number == 0) return;
        User target = DataStore.users.get(number - 1);
        System.out.println("Set a temporary password for " + target.getUsername() + ".");
        AuthService.applyPassword(target, AuthService.readNewPassword(target.getUsername()), true);
        DataStore.saveUsers();
        DataStore.audit(admin.getUsername(), "PASSWORD_RESET", "for " + target.getUsername());
        System.out.println("Password reset and account unlocked. The user must choose a new password at the next login.");
    }

    public static void viewAuditLog() {
        Ui.title("Audit log (last 20 entries)");
        List<String> lines = DataStore.readAuditTail(20);
        if (lines.isEmpty()) System.out.println("The audit log is empty.");
        lines.forEach(System.out::println);
    }
}