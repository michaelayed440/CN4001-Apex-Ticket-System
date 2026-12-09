import java.util.Locale;

public class MoneyEntry {
    private final String date;
    private final int ticketId;
    private final double amount;
    private final String recordedBy;

    public MoneyEntry(String date, int ticketId, double amount, String recordedBy) {
        this.date = date;
        this.ticketId = ticketId;
        this.amount = amount;
        this.recordedBy = recordedBy;
    }

    public String getDate() { return date; }
    public int getTicketId() { return ticketId; }
    public double getAmount() { return amount; }
    public String getRecordedBy() { return recordedBy; }

    public String toLine() {
        return String.format(Locale.US, "%s|%d|%.2f|%s", date, ticketId, amount, recordedBy);
    }

    public static MoneyEntry fromLine(String line) {
        String[] f = line.split("\\|", -1);
        if (f.length != 4) throw new IllegalArgumentException("damaged money record");
        return new MoneyEntry(f[0], Integer.parseInt(f[1]), Double.parseDouble(f[2]), f[3]);
    }
}
