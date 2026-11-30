import java.util.ArrayList;

public class AdminService {

    public static double changeLabourRate(double[] labourRates, int serviceIndex, double newRate) {
        double oldRate = labourRates[serviceIndex];
        labourRates[serviceIndex] = newRate;
        return oldRate;
    }

    public static ArrayList<MoneyEntry> entriesFor(ArrayList<MoneyEntry> money, String date) {
        ArrayList<MoneyEntry> result = new ArrayList<>();
        for (MoneyEntry entry : money) {
            if (entry.getDate().equals(date)) result.add(entry);
        }
        return result;
    }

    public static double sumAmounts(ArrayList<MoneyEntry> entries, int startIndex) {
        double total = 0;
        for (int i = startIndex; i < entries.size(); i++) {
            total += entries.get(i).getAmount();
        }
        return total;
    }

    public static boolean createUser(ArrayList<User> users, String username, String role,
                                     String password, String plates) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) return false;
        }
        users.add(AuthService.newUser(username, role, password, plates, true));
        return true;
    }

    public static void resetPassword(User user, String password) {
        AuthService.applyPassword(user, password, true);   // also unlocks the account
    }

    public static ArrayList<String> getAuditLog(ArrayList<String> auditLog) {
        ArrayList<String> result = new ArrayList<>();
        int firstIndex = Math.max(0, auditLog.size() - 20);
        for (int i = firstIndex; i < auditLog.size(); i++) {
            result.add(auditLog.get(i));
        }
        return result;
    }

    public static void userManagementMenu(User admin) {
        boolean back = false;
        while (!back) {
            Ui.title("USER MANAGEMENT");
            System.out.println("1. List accounts");
            System.out.println("2. Create an account (staff or customer)");
            System.out.println("3. Reset a password");
            System.out.println("4. Unlock an account");
            System.out.println("5. Back");
            int choice = InputHelper.readInt("Choose an option: ", 1, 5);

            if (choice == 1) {
                listUsers();
            } else if (choice == 2) {
                createUserMenu(admin);
            } else if (choice == 3) {
                resetPasswordMenu(admin);
            } else if (choice == 4) {
                unlockMenu(admin);
            } else {
                back = true;
            }
        }
    }

    private static void listUsers() {
        System.out.println();
        System.out.printf("%-20s %-24s %-8s %s%n", "Username", "Role", "Status", "Plates");
        for (User u : DataStore.users) {
            String status = u.isLocked() ? "LOCKED" : "Active";
            System.out.printf("%-20s %-24s %-8s %s%n",
                    u.getUsername(), u.roleLabel(), status, u.getPlates().isEmpty() ? "-" : u.getPlates());
        }
    }

    private static void createUserMenu(User admin) {
        System.out.println("Account type: 1. Mechanic / Front Desk   2. Customer");
        int type = InputHelper.readInt("Choose a type: ", 1, 2);
        String role = (type == 1) ? User.STAFF : User.CUSTOMER;

        String username = InputHelper.readUsername("Username for the new account: ");
        if (AuthService.findUser(username) != null) {
            System.out.println("That username is already taken.");
            return;
        }

        String plates = "";
        if (role.equals(User.CUSTOMER)) {
            plates = InputHelper.readPlate("Customer's license plate: ");
            while (InputHelper.readYesNo("Add another plate? (Y/N): ")) {
                String extra = InputHelper.readPlate("License plate: ");
                if (!plates.contains(extra)) {
                    plates = plates + "," + extra;
                }
            }
        }

        System.out.println("Set a temporary password. The user must change it at first login.");
        String password = AuthService.readNewPassword(username);

        createUser(DataStore.users, username, role, password, plates);
        DataStore.saveUsers();
        DataStore.audit(admin.getUsername(), "USER_CREATED", username + " (" + role + ")");
        System.out.println("Account created for " + username + ".");
    }

    private static User pickUser(String prompt) {
        String username = InputHelper.readLine(prompt);
        User user = AuthService.findUser(username);
        if (user == null) {
            System.out.println("No account with that username.");
        }
        return user;
    }

    private static void resetPasswordMenu(User admin) {
        User user = pickUser("Username to reset: ");
        if (user == null) {
            return;
        }
        if (user.getUsername().equalsIgnoreCase(admin.getUsername())) {
            System.out.println("Use \"Change My Password\" in the main menu for your own account.");
            return;
        }

        System.out.println("Set a temporary password. The user must change it at next login.");
        String password = AuthService.readNewPassword(user.getUsername());

        resetPassword(user, password);
        DataStore.saveUsers();
        DataStore.audit(admin.getUsername(), "PASSWORD_RESET", user.getUsername());
        System.out.println("Password reset for " + user.getUsername() + ".");
    }

    private static void unlockMenu(User admin) {
        User user = pickUser("Username to unlock: ");
        if (user == null) {
            return;
        }
        if (!user.isLocked()) {
            System.out.println("That account is not locked.");
            return;
        }

        user.unlock();
        DataStore.saveUsers();
        DataStore.audit(admin.getUsername(), "ACCOUNT_UNLOCKED", user.getUsername());
        System.out.println("Account unlocked for " + user.getUsername() + ".");
    }

    public static void viewAuditLog() {
        Ui.title("AUDIT LOG (last 20 entries)");
        ArrayList<String> entries = getAuditLog(DataStore.readAuditTail(20));
        if (entries.isEmpty()) {
            System.out.println("The audit log is empty.");
            return;
        }
        for (String entry : entries) {
            System.out.println(entry);
        }
    }

    public static void moneyLogMenu() {
        throw new UnsupportedOperationException("Unimplemented method 'moneyLogMenu'");
    }

    public static void labourRatesMenu(User user) {
        throw new UnsupportedOperationException("Unimplemented method 'labourRatesMenu'");
    }
}