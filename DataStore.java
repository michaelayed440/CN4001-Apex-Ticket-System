import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private static final String USERS_FILE = "data/users.txt";
    private static final String TICKETS_FILE = "data/tickets.txt";
    private static final String PARTS_FILE = "data/parts.txt";
    private static final String MONEY_FILE = "data/money_log.txt";
    private static final String RATES_FILE = "data/labour_rates.txt";
    private static final String AUDIT_FILE = "data/audit.log";
    private static final String ERROR_FILE = "data/errors.log";

    public static final int LOW_STOCK = 3;

    public static ArrayList<User> users = new ArrayList<>();
    public static ArrayList<Ticket> tickets = new ArrayList<>();   
    public static ArrayList<Part> parts = new ArrayList<>();
    public static ArrayList<MoneyEntry> money = new ArrayList<>();

    public static double[] labourRates = {35.00, 55.00, 45.00, 40.00, 40.00};

    public static boolean load() {
        try {
            Files.createDirectories(Paths.get("data"));
            int skipped = 0;   

            for (String line : readLines(USERS_FILE)) {
                try {
                    users.add(User.fromLine(line));
                } catch (IllegalArgumentException e) {
                    skipped++;
                }
            }

            for (String line : readLines(TICKETS_FILE)) {
                try {
                    tickets.add(Ticket.fromLine(line));
                } catch (IllegalArgumentException e) {
                    skipped++;
                }
            }

            for (String line : readLines(PARTS_FILE)) {
                try {
                    parts.add(Part.fromLine(line));
                } catch (IllegalArgumentException e) {
                    skipped++;
                }
            }

            for (String line : readLines(MONEY_FILE)) {
                try {
                    money.add(MoneyEntry.fromLine(line));
                } catch (IllegalArgumentException e) {
                    skipped++;
                }
            }

            for (String line : readLines(RATES_FILE)) {
                String[] values = line.split("\\|");
                if (values.length == labourRates.length) {
                    try {
                        for (int i = 0; i < labourRates.length; i++) {
                            labourRates[i] = Double.parseDouble(values[i]);
                        }
                    } catch (NumberFormatException e) {
                        skipped++;
                    }
                }
            }

            if (skipped > 0) {
                System.out.println("Note: " + skipped + " damaged record(s) in the data files were skipped.");
            }
            return true;
        } catch (IOException e) {
            logError("load data", e);
            return false;
        }
    }

    private static ArrayList<String> readLines(String fileName) throws IOException {
        ArrayList<String> result = new ArrayList<>();
        if (Files.exists(Paths.get(fileName))) {
            List<String> allLines = Files.readAllLines(Paths.get(fileName));
            for (String line : allLines) {
                if (!line.isBlank()) {
                    result.add(line);
                }
            }
        }
        return result;
    }

    public static void saveUsers() {
        ArrayList<String> lines = new ArrayList<>();
        for (User u : users) {
            lines.add(u.toLine());
        }
        writeFile(USERS_FILE, lines);
    }

    public static void saveTickets() {
        ArrayList<String> lines = new ArrayList<>();
        for (Ticket t : tickets) {
            lines.add(t.toLine());
        }
        writeFile(TICKETS_FILE, lines);
    }

    public static void saveParts() {
        ArrayList<String> lines = new ArrayList<>();
        for (Part p : parts) {
            lines.add(p.toLine());
        }
        writeFile(PARTS_FILE, lines);
    }

    public static void saveMoney() {
        ArrayList<String> lines = new ArrayList<>();
        for (MoneyEntry m : money) {
            lines.add(m.toLine());
        }
        writeFile(MONEY_FILE, lines);
    }

    public static void saveRates() {
        String line = "";
        for (int i = 0; i < labourRates.length; i++) {
            if (i > 0) {
                line = line + "|";
            }
            line = line + labourRates[i];
        }

        ArrayList<String> lines = new ArrayList<>();
        lines.add(line);
        writeFile(RATES_FILE, lines);
    }

    private static void writeFile(String fileName, ArrayList<String> lines) {
        try {
            Files.write(Paths.get(fileName), lines);
        } catch (IOException e) {
            logError("save " + fileName, e);
            System.out.println("WARNING: Your changes could not be saved to disk. Please tell the Workshop Manager.");
        }
    }

    public static void audit(String user, String action, String details) {
        appendLine(AUDIT_FILE, now() + " | " + clean(user) + " | " + action + " | " + clean(details));
    }

    public static ArrayList<String> readAuditTail(int count) {
        ArrayList<String> tail = new ArrayList<>();
        try {
            ArrayList<String> all = readLines(AUDIT_FILE);
            int start = all.size() - count;
            if (start < 0) {
                start = 0;
            }
            for (int i = start; i < all.size(); i++) {
                tail.add(all.get(i));
            }
        } catch (IOException e) {
            logError("read audit log", e);
        }
        return tail;
    }

    public static void logError(String where, Exception e) {
        appendLine(ERROR_FILE, now() + " | " + clean(where) + " | " + e.getClass().getSimpleName());
    }

    private static void appendLine(String fileName, String line) {
        try {
            FileWriter writer = new FileWriter(fileName, true);   
            writer.write(line + "\n");
            writer.close();
        } catch (IOException e) {

        }
    }

    private static String clean(String text) {
        String cleaned = text.replace("|", "_");
        cleaned = cleaned.replace("\r", "_");
        cleaned = cleaned.replace("\n", "_");
        if (cleaned.length() > 120) {
            cleaned = cleaned.substring(0, 120);
        }
        return cleaned;
    }

    public static int nextTicketId() {
        if (tickets.isEmpty()) {
            return 1001;
        }
        return tickets.get(tickets.size() - 1).getId() + 1;
    }

    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public static String today() {
        return LocalDate.now().toString();
    }
}