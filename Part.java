import java.util.Locale;

public class Part {
    private final String name;
    private int quantity;
    private double unitPrice;

    public Part(String name, int quantity, double unitPrice) {
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public String toLine() {
        return String.format(Locale.US, "%s|%d|%.2f", name, quantity, unitPrice);
    }

    public static Part fromLine(String line) {
        String[] f = line.split("\\|", -1);
        if (f.length != 3) throw new IllegalArgumentException("damaged part record");
        return new Part(f[0], Integer.parseInt(f[1]), Double.parseDouble(f[2]));
    }
}
