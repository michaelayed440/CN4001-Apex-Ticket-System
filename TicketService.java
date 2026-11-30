import java.util.ArrayList;
public class TicketService {
   public static void createTicket(User staff) {
    Ui.title("Create a new repair Ticket");
    String plate = InputHelper.readPlate("License plate number: ");
    String name = InputHelper.readName("Customer name: ");
    String phone = InputHelper.readPhone("Customer phone number: ");
    String address = InputHelper.readAddress("Customer address: ");
    for(int i = 0; i < Ticket.SERVICE_TYPES.length; i++) {
        System.out.println((i + 1) + ". " + Ticket.SERVICE_TYPES[i]);
    }
    int type = InputHelper.readInt("Select service type: ",1,Ticket.SERVICE_TYPES.length);
    type = type - 1;
    String details = InputHelper.readText("Describe the issue: ", 3, 200);
    if(!InputHelper.readYesNo("Save this ticket? (y/n):")) {
        return; }
        Ticket t = new Ticket(DataStore.nextTicketId(),plate,name,phone,address,type,details,Ticket.WAITING,staff.getUsername(),DataStore.now());
        DataStore.tickets.add(t);
        DataStore.saveTickets();
        DataStore.audit(staff.getUsername(),"Created ticket", "#" + t.getId() + "plate" + plate);
        System.out.println("Ticket #" + t.getId() + " created successfully."); }
        public static void updateStatus(User staff) {
            Ui.title("Update ticket status");
            if(!showActiveTickets()) {
                return; }
                Ticket t = null;
                while(t == null) {
                    int id = InputHelper.readInt("Ticket ID(0 to cancel): ", 0, 9999999);
                    if(id == 0) {
                        return; }
                        int index = findTicketIndex(id);
                        if(index == -1) {
                            System.out.println("Ticket not found."); }
                            else {
                                t = DataStore.tickets.get(index);
                            if(!t.isActive()) {
                                System.out.println("Ticket is already completed.");
                                t = null;
                            }
                        }}
                        System.out.println("1." + Ticket.WAITING);
                        System.out.println("2." + Ticket.IN_PROGRESS);
                        System.out.println("3." + Ticket.READY);
                        System.out.println("0. Cancel");
                        int choice = InputHelper.readInt("Select new status: ", 0, 3);
                        if(choice == 0) {
                            return; }
                            String status ="";
                            if(choice == 1) {
                                status = Ticket.WAITING; }
                                else if(choice == 2) {
                                    status = Ticket.IN_PROGRESS; }
                                    else {
                                        status = Ticket.READY; }
                                        if(status.equals(t.getStatus())) {
                                            System.out.println("Ticket is already in that status.");
                                        return; }
                                        if(status.equals(Ticket.READY)) {
                                            completeTicket(t, staff);
                                            return; }
                                        String old = t.getStatus();
                                        t.setStatus(status);
                                        DataStore.saveTickets();
                                        DataStore.audit(staff.getUsername(),"Updated ticket status", "#" + t.getId() + "from" + old + "to" + status);
                                        System.out.println("Status updated to " + status); }
                                        
                                        private static void completeTicket(Ticket t, User staff) {
                                            double rate = DataStore.labourRates[t.getServiceType()];
                                            double hours = InputHelper.readAmount("Enter labour hours: ", 0, 100);
                                            double labour = hours * rate;
                                            double partsCost = 0;
                                            ArrayList<Part> used = new ArrayList<>();
                                            ArrayList<Integer> quantities = new ArrayList<>();
                                            String summary = "";
                                            while(InputHelper.readYesNo("Were spare parts used? (y/n): ")) {
                                                ArrayList<Part> available = new ArrayList<>();
                                                for(int i = 0; i < DataStore.parts.size(); i++) {
                                                    Part p = DataStore.parts.get(i);
                                                    if(p.getQuantity() > 0) {
                                                        available.add(p);
                                                    }
                                                }
                                                if(available.size() == 0) {
                                                    System.out.println("No parts in stock.");
                                                    break; }
                                                    for(int i = 0; i < available.size(); i++) {
                                                        Part p = available.get(i);
                                                        System.out.println((i + 1) + ". " + p.getName() + "|Stock: " + p.getQuantity() + "|Price: " + Ui.money(p.getPrice())); }
                                                        int number = InputHelper.readInt("Part number: ", 1, available.size());
                                                        Part p = available.get(number - 1);
                                                        int qty = InputHelper.readInt("Quantity: ", 1, p.getQuantity());
                                                        p.setQuantity(p.getQuantity() - qty);
                                                        used.add(p);
                                                        quantities.add(qty);
                                                        partsCost = partsCost + (p.getPrice() * qty);
                                                        if(summary.equals("")) {
                                                            summary = p.getName() + " x " + qty;
                                                        } else {
                                                            summary = summary + ", " + p.getName() + " x " + qty; }
                                                        }
                                                            System.out.println("Labour: " + Ui.money(labour));
                                                            System.out.println("Parts: " + Ui.money(partsCost));
                                                            System.out.println("Total: " + Ui.money(labour + partsCost));
                                                            if(!InputHelper.readYesNo("Complete this ticket? (y/n): ")) {
                                                                for(int i = 0; i < used.size(); i++) {
                                                                    Part p = used.get(i);
                                                                    int qty = quantities.get(i);
                                                                    p.setQuantity(p.getQuantity() + qty); }

                                                                    System.out.println("Cancelled.");
                                                                    return; }
                                                                    t.complete(hours, labour, partsCost, summary);
                                                                    DataStore.money.add(new MoneyEntry(DataStore.today(), t.getId(), t.getTotal(), staff.getUsername()));
                                                                    DataStore.saveTickets();
                                                                    DataStore.saveParts();
                                                                    DataStore.saveMoney();
                                                                    DataStore.audit(staff.getUsername(),"TICKET_COMPLETE", "#" + t.getId() + "Total: $" + Ui.money(t.getTotal()));
                                                                    System.out.println("Ticket completed. Total: " + Ui.money(t.getTotal()));
                                                                    for(int i = 0; i < used.size(); i++) {
                                                                        Part p = used.get(i);
                                                                        if(p.getQuantity() == 0) {
                                                                            System.out.println("Part " + p.getName() + " is out of stock.");
                                                                        } else if(p.getQuantity() <= DataStore.LOW_STOCK) {
                                                                            System.out.println("Part " + p.getName() + " has low stock.");
                                                                        }
                                                                    }}

                                                                        public static int findTicketIndex(int id) {
                                                                            for(int i = 0; i < DataStore.tickets.size(); i++) {
                                                                                if(DataStore.tickets.get(i).getId() == id) {
                                                                                    return i; }
                                                                            }
                                                                            return -1; }
                                                                            public static boolean showActiveTickets() {
                                                                                Ui.title("Active tickets");
                                                                                boolean found = false;
                                                                                for(int i = 0; i < DataStore.tickets.size(); i++) {
                                                                                    Ticket t = DataStore.tickets.get(i);
                                                                                    if(t.isActive()) {
                                                                                        println(t);
                                                                                        found = true; }
                                                                                }
                                                                                if(!found) {
                                                                                    System.out.println("No active tickets found."); }
                                                                                    return found; }
                                                                                    public static void searchHistory(User viewer) {
                                                                                        Ui.title("Search vehicle history");
                                                                                        String plate = InputHelper.readPlate("license plate number: ");
                                                                                        ArrayList<Ticket> found = new ArrayList<Ticket>();
                                                                                        for(int i = 0; i < DataStore.tickets.size(); i++) {
                                                                                            Ticket t = DataStore.tickets.get(i);
                                                                                            if(t.getPlate().equals(plate)) {
                                                                                                println(t);
                                                                                                found.add(t); }
                                                                                        }

                                                                                        if(found.size() == 0) {
                                                                                            System.out.println("No tickets found.");
                                                                                            return; }

                                                                                            while (true) {
                                                                                                int id = InputHelper.readInt("Enter ticket ID to view details (0 to cancel): ", 0, 9999999);
                                                                                                if(id == 0) {
                                                                                                    return; }
                                                                                                    boolean exists = false;
                                                                                                    for(int i = 0; i < found.size(); i++) {
                                                                                                        Ticket t = found.get(i);
                                                                                                        if(t.getId() == id) {
                                                                                                            printDetails(t, viewer);
                                                                                                            exists = true;
                                                                                                            break; }
                                                                                                    }
                                                                                                    if(!exists) {
                                                                                                        System.out.println("Ticket not found in this list"); }
                                                                                                    }
                                                                                                }

                                                                                                    public static void showCustomerTickets(User customer, boolean onlyActive) {
                                                                                                        if(onlyActive) {
                                                                                                            Ui.title("My vehicle status");
                                                                                                        } else {
                                                                                                            Ui.title("My service history");
                                                                                                        }
                                                                                                        boolean found = false;
                                                                                                        for(int i = 0; i < DataStore.tickets.size(); i++) {
                                                                                                            Ticket t = DataStore.tickets.get(i);
                                                                                                            if(customer.ownsPlate(t.getPlate())) {
                                                                                                                if(!onlyActive || t.isActive()) {
                                                                                                                    printDetails(t, customer);
                                                                                                                    found = true; }
                                                                                                            }
                                                                                                        }
                                                                                                        if(!found) {
                                                                                                            System.out.println("No tickets found."); }
                                                                                                    }
                                                                                                    private static void println(Ticket t) {
                                                                                                        System.out.println(t.getId() + " | " + t.getPlate() + " | " + t.getServiceLabel() + " | " + t.getStatus() + " | " + t.getCreatedOn()); }
                                                                                                        
                                                                                                        private static void printDetails(Ticket t, User viewer) {
                                                                                                            System.out.println("Ticket #" + t.getId() + "|" + t.getPlate());
                                                                                                            System.out.println("Service: " + t.getServiceLabel() + "-" + t.getDetails());
                                                                                                            System.out.println("Status: " + t.getStatus() + "|Created: " + t.getCreatedOn());

                                                                                                            if(!viewer.getRole().equals(User.CUSTOMER)) {
                                                                                                                System.out.println("Customer: " + t.getCustomerName() + "|Phone: " + t.getPhone());
                                                                                                                if(viewer.getRole().equals(User.ADMIN)) {
                                                                                                                    System.out.println("Address: " + t.getAddress()); }
                                                                                                            }
                                                                                                            if(!t.isActive()) {
                                                                                                                System.out.println("Labour: " + Ui.money(t.getLabourCost()) + "|Parts: " + Ui.money(t.getPartsCost()) + "|Total: " + Ui.money(t.getTotal()));
                                                                                                                System.out.println("Parts used: " + t.getPartsSummary()); }
                                                                                                            }
                                                                                                         }
                                                                                    
                                                                                

                                                                    
                                                                
                                                            

                                                        


                                            

        
    
    

