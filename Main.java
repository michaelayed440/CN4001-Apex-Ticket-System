public class Main {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  Apex Auto Repair & Service Center");
        System.out.println("  Vehicle Service & Repair Ticket System");
        System.out.println("==============================================");

        if (!DataStore.load()) {
            System.out.println("The system could not open its data files. Please contact the Workshop Manager.");
            return;
        }

        if (DataStore.users.isEmpty()) {
            AuthService.firstRunSetup();
        }

        boolean running = true;
        while (running) {
            User user = AuthService.login();

            if (user == null) {
                running = false;
            } else {
                if (user.isMustChangePassword()) {
                    AuthService.forcePasswordChange(user);
                }

                if (user.getRole().equals(User.ADMIN)) {
                    adminMenu(user);
                } else if (user.getRole().equals(User.STAFF)) {
                    staffMenu(user);
                } else {
                    customerMenu(user);
                }

                DataStore.audit(user.getUsername(), "LOGOUT", "");
                running = InputHelper.readYesNo("Sign in as another user? (Y/N): ");
            }
        }
        System.out.println("Goodbye.");
    }

    private static void adminMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            Ui.title("MAIN MENU - " + user.roleLabel() + " (" + user.getUsername() + ")");
            System.out.println("1. Inventory Control (spare parts)");
            System.out.println("2. Labour Rates");
            System.out.println("3. Daily Money Logs");
            System.out.println("4. User Management (accounts, reset passwords)");
            System.out.println("5. Search Vehicle History");
            System.out.println("6. View Active Tickets");
            System.out.println("7. View Audit Log");
            System.out.println("8. Change My Password");
            System.out.println("9. Log Out");
            int choice = InputHelper.readInt("Choose an option: ", 1, 9);

            if (choice == 1) {
                InventoryService.inventoryMenu(user);
            } else if (choice == 2) {
                AdminService.labourRatesMenu(user);
            } else if (choice == 3) {
                AdminService.moneyLogMenu();
            } else if (choice == 4) {
                AdminService.userManagementMenu(user);
            } else if (choice == 5) {
                TicketService.searchHistory(user);
            } else if (choice == 6) {
                TicketService.showActiveTickets();
            } else if (choice == 7) {
                AdminService.viewAuditLog();
            } else if (choice == 8) {
                AuthService.changeOwnPassword(user);
            } else {
                loggedIn = false;
            }
        }
    }

    private static void staffMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            Ui.title("MAIN MENU - " + user.roleLabel() + " (" + user.getUsername() + ")");
            System.out.println("1. Ticket Management (create a new ticket)");
            System.out.println("2. Status Update");
            System.out.println("3. Search Vehicle History");
            System.out.println("4. View Active Tickets");
            System.out.println("5. View Spare Parts");
            System.out.println("6. Change My Password");
            System.out.println("7. Log Out");
            int choice = InputHelper.readInt("Choose an option: ", 1, 7);

            if (choice == 1) {
                TicketService.createTicket(user);
            } else if (choice == 2) {
                TicketService.updateStatus(user);
            } else if (choice == 3) {
                TicketService.searchHistory(user);
            } else if (choice == 4) {
                TicketService.showActiveTickets();
            } else if (choice == 5) {
                InventoryService.listParts();
            } else if (choice == 6) {
                AuthService.changeOwnPassword(user);
            } else {
                loggedIn = false;
            }
        }
    }

    private static void customerMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            Ui.title("MAIN MENU - " + user.roleLabel() + " (" + user.getUsername() + ")");
            System.out.println("1. My Vehicle Status (jobs in progress)");
            System.out.println("2. My Service History");
            System.out.println("3. Change My Password");
            System.out.println("4. Log Out");
            int choice = InputHelper.readInt("Choose an option: ", 1, 4);

            if (choice == 1) {
                TicketService.showCustomerTickets(user, true);
            } else if (choice == 2) {
                TicketService.showCustomerTickets(user, false);
            } else if (choice == 3) {
                AuthService.changeOwnPassword(user);
            } else {
                loggedIn = false;
            }
        }
    }
}