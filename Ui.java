public class Ui {

    public static String money(double price) {
        return String.format("$%.2f", price);
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static void title(String text) {
        String line = "=".repeat(50);
        System.out.println();
        System.out.println(line);
        System.out.println("  " + text.toUpperCase());
        System.out.println(line);
    }
}