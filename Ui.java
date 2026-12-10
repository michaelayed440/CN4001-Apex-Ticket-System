import java.util.Locale;

public class Ui {
    public static String money(double value) {
        return String.format(Locale.US, "$%.2f", value);
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public static void title(String text) {
        System.out.println("\n=== " + text + " ===");
    }
}
