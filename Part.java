public class Part {
    private String name;
    private int quantity;
    private double price;

    public Part(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(double price) { this.price = price; }

    public static Part fromLine(String line) {
        throw new UnsupportedOperationException("Unimplemented method 'fromLine'");
    }

    public String toLine() {
        throw new UnsupportedOperationException("Unimplemented method 'toLine'");
    }
}