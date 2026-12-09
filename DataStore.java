import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DataStore {
    private static final Path DIR = Paths.get("data");
    private static final Path USERS_FILE = DIR.resolve("users.txt");
    private static final Path TICKETS_FILE = DIR.resolve("tickets.txt");
    private static final Path PARTS_FILE = DIR.resolve("parts.txt");
    private static final Path MONEY_FILE = DIR.resolve("money_log.txt");
    private static final Path RATES_FILE = DIR.resolve("labour_rates.txt");
    private static final Path AUDIT_FILE = DIR.resolve("audit.log");
    private static final Path ERROR_FILE = DIR.resolve("errors.log");

    public static final int LOW_STOCK = 3;

    public static final ArrayList<User> users = new ArrayList<>();
    public static final ArrayList<Ticket> tickets = new ArrayList<>();
    public static final ArrayList<Part> parts = new ArrayList<>();
    public static final ArrayList<MoneyEntry> money = new ArrayList<>();

    public static final double[] labourRates = {35.00, 55.00, 45.00, 40.00, 40.00};

    public static boolean load() {
        try {
            Files.createDirectories(DIR);
            int skipped = loadInto(users, USERS_FILE, User::fromLine)
                    + loadInto(tickets, TICKETS_FILE, Ticket::fromLine)
                    + loadInto(parts, PARTS_FILE, Part::fromLine)
                    + loadInto(money, MONEY_FILE, MoneyEntry::fromLine);
            for (String line : readLines(RATES_FILE)) {
                String[] f = line.split("\\|", -1);
                if (f.length != labourRates.length) continue;
                try {
                    for (int i = 0; i < f.length; i++) labourRates[i] = Double.parseDouble(f[i]);
                } catch (NumberFormatException e) {
                    skipped++;
                }
            }
            tickets.sort(Comparator.comparingInt(Ticket::getId));
            if (skipped > 0) System.out.println("Note: " + skipped + " damaged record(s) in the data files were skipped.");
            return true;
        } catch (IOException e) {
            logError("load data", e);
            return false;
        }
    }

    private static <T> int loadInto(List<T> list, Path file, Function<String, T> parser) throws IOException {
        int skipped = 0;
        for (String line : readLines(file)) {
            try {
                list.add(parser.apply(line));
            } catch (IllegalArgumentException e) {
                skipped++;
            }
        }
        return skipped;
    }

    private static List<String> readLines(Path file) throws IOException {
        if (!Files.exists(file)) return new ArrayList<>();
        return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .filter(line -> !line.isBlank()).collect(Collectors.toList());
    }

    private static <T> void save(Path file, List<T> items, Function<T, String> toLine) {
        writeFile(file, items.stream().map(toLine).collect(Collectors.toList()));
    }

    public static void saveUsers() { save(USERS_FILE, users, User::toLine); }
    public static void saveTickets() { save(TICKETS_FILE, tickets, Ticket::toLine); }
    public static void saveParts() { save(PARTS_FILE, parts, Part::toLine); }
    public static void saveMoney() { save(MONEY_FILE, money, MoneyEntry::toLine); }

    public static void saveRates() {
        writeFile(RATES_FILE, List.of(Arrays.stream(labourRates)
                .mapToObj(r -> String.format(Locale.US, "%.2f", r)).collect(Collectors.joining("|"))));
    }

    private static void writeFile(Path target, List<String> lines) {
        try {
            Path temp = target.resolveSibling(target.getFileName() + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            logError("save " + target.getFileName(), e);
            System.out.println("WARNING: Your changes could not be saved to disk. Please tell the Workshop Manager.");
        }
    }

    public static void audit(String user, String action, String details) {
        appendLine(AUDIT_FILE, now() + " | " + clean(user) + " | " + action + " | " + clean(details));
    }

    public static List<String> readAuditTail(int count) {
        try {
            List<String> all = readLines(AUDIT_FILE);
            return all.subList(Math.max(0, all.size() - count), all.size());
        } catch (IOException e) {
            logError("read audit log", e);
            return new ArrayList<>();
        }
    }

    public static void logError(String where, Exception e) {
        appendLine(ERROR_FILE, now() + " | " + clean(where) + " | " + e.getClass().getSimpleName());
    }

    private static void appendLine(Path file, String line) {
        try {
            Files.createDirectories(DIR);
            Files.write(file, (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }

    private static String clean(String text) {
        String cleaned = text.replaceAll("[\\r\\n|]", "_");
        return cleaned.length() > 120 ? cleaned.substring(0, 120) : cleaned;
    }

    public static int nextTicketId() {
        return tickets.isEmpty() ? 1001 : tickets.get(tickets.size() - 1).getId() + 1;
    }

    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public static String today() {
        return LocalDate.now().toString();
    }
}
