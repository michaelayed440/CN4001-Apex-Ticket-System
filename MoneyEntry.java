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

    public String getDate() {
        return date;
    }

    public int getTicketId() {
        return ticketId;
    }

    public double getAmount() {
        return amount;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public String toLine() {
        return date + "|" + ticketId + "|" + String.format("%.2f", amount)
                + "|" + recordedBy;
    }

    public static MoneyEntry fromLine(String line) {
        String[] parts = line.split("\\|", -1);
        return new MoneyEntry(parts[0], Integer.parseInt(parts[1]),
                Double.parseDouble(parts[2]), parts[3]);
    }
}
