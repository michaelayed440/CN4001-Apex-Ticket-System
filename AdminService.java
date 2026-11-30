import java.util.ArrayList;

public class AdminService {
    public static double changeLabourRate(double[] labourRates, int serviceIndex, double newRate) {
        double oldRate = labourRates[serviceIndex];
        labourRates[serviceIndex] = newRate;
        return oldRate;
    }

    public static ArrayList<MoneyEntry> entriesFor(ArrayList<MoneyEntry> money, String date) {
        ArrayList<MoneyEntry> result = new ArrayList<>();
        for (MoneyEntry entry : money) {
            if (entry.getDate().equals(date)) result.add(entry);
        }
        return result;
    }

    public static double sumAmounts(ArrayList<MoneyEntry> entries, int startIndex) {
        double total = 0;
        for (int i = startIndex; i < entries.size(); i++) {
            total += entries.get(i).getAmount();
        }
        return total;
    }

    public static boolean createUser(ArrayList<User> users, String username, String role,
                                     String password, String plates) {
        for (User user : users) {
            if (user.getUsername().equals(username)) return false;
        }
        users.add(new User(username, role, password, plates));
        return true;
    }

    public static void resetPassword(User user, String password) {
        user.setPassword(password);
        user.setLocked(false);
        user.setMustChangePassword(true);
    }

    public static ArrayList<String> getAuditLog(ArrayList<String> auditLog) {
        ArrayList<String> result = new ArrayList<>();
        int firstIndex = Math.max(0, auditLog.size() - 20);
        for (int i = firstIndex; i < auditLog.size(); i++) {
            result.add(auditLog.get(i));
        }
        return result;
    }
}
