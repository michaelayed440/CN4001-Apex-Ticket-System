public class Main {

    public static void main(String[] args) {
        System.out.println("==============================================\n  Apex Auto Repair & Service Center\n  Vehicle Service & Repair Ticket System\n==============================================");

        if (!DataStore.load()) {
            System.out.println("The system could not open its data files. Please contact the Workshop Manager.");
            return;
        }
        if (DataStore.users.isEmpty()) AuthService.firstRunSetup();

        while (true) {
            User user = AuthService.login();
            if (user == null) break;
            if (user.isMustChangePassword()) AuthService.forcePasswordChange(user);
            if (user.getRole().equals(User.ADMIN)) adminMenu(user);
            else if (user.getRole().equals(User.STAFF)) staffMenu(user);
            else customerMenu(user);
            DataStore.audit(user.getUsername(), "LOGOUT", "");
            if (!InputHelper.readYesNo("Sign in as another user? (Y/N): ")) break;
        }
        System.out.println("Goodbye.");
    }

    private static void adminMenu(User user) {
        while (true) {
            header(user);
            System.out.println("1. Inventory Control (spare parts)\n2. Labour Rates\n3. Daily Money Logs\n4. User Management (accounts, reset passwords)\n5. Search Vehicle History\n6. View Active Tickets\n7. View Audit Log\n8. Change My Password\n9. Log Out");
            int choice = InputHelper.readInt("Choose an option: ", 1, 9);
            if (choice == 9) return;
            try {
                switch (choice) {
                    case 1: InventoryService.inventoryMenu(user); break;
                    case 2: AdminService.labourRatesMenu(user); break;
                    case 3: AdminService.moneyLogMenu(); break;
                    case 4: AdminService.userManagementMenu(user); break;
                    case 5: TicketService.searchHistory(user); break;
                    case 6: TicketService.showActiveTickets(); break;
                    case 7: AdminService.viewAuditLog(); break;
                    default: AuthService.changeOwnPassword(user);
                }
            } catch (RuntimeException e) {
                reportProblem("admin menu option " + choice, e);
            }
        }
    }

    private static void staffMenu(User user) {
        while (true) {
            header(user);
            System.out.println("1. Ticket Management (create a new ticket)\n2. Status Update\n3. Search Vehicle History\n4. View Active Tickets\n5. View Spare Parts\n6. Change My Password\n7. Log Out");
            int choice = InputHelper.readInt("Choose an option: ", 1, 7);
            if (choice == 7) return;
            try {
                switch (choice) {
                    case 1: TicketService.createTicket(user); break;
                    case 2: TicketService.updateStatus(user); break;
                    case 3: TicketService.searchHistory(user); break;
                    case 4: TicketService.showActiveTickets(); break;
                    case 5: InventoryService.listParts(); break;
                    default: AuthService.changeOwnPassword(user);
                }
            } catch (RuntimeException e) {
                reportProblem("staff menu option " + choice, e);
            }
        }
    }

    private static void customerMenu(User user) {
        while (true) {
            header(user);
            System.out.println("1. My Vehicle Status (jobs in progress)\n2. My Service History\n3. Change My Password\n4. Log Out");
            int choice = InputHelper.readInt("Choose an option: ", 1, 4);
            if (choice == 4) return;
            try {
                switch (choice) {
                    case 1: TicketService.showCustomerTickets(user, true); break;
                    case 2: TicketService.showCustomerTickets(user, false); break;
                    default: AuthService.changeOwnPassword(user);
                }
            } catch (RuntimeException e) {
                reportProblem("customer menu option " + choice, e);
            }
        }
    }

    private static void header(User user) {
        Ui.title("MAIN MENU - " + user.roleLabel() + " (" + user.getUsername() + ")");
    }

    private static void reportProblem(String where, RuntimeException e) {
        DataStore.logError(where, e);
        System.out.println("Something went wrong and that action was cancelled. Please try again.");
    }
}
