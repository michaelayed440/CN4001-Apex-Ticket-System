// A person who can log in to the system.
// We never save the password. We only save a salt and a hash (see Security.java).
public class User {

    // the three roles
    public static final String ADMIN = "ADMIN";       // Workshop Manager
    public static final String STAFF = "STAFF";       // Mechanic / Front Desk
    public static final String CUSTOMER = "CUSTOMER"; // Customer

    // information about the user
    private String username;
    private String role;
    private String salt;
    private String hash;
    private int failedAttempts;         // wrong passwords in a row
    private long lockedUntil;           // time in milliseconds (0 = not locked)
    private boolean mustChangePassword; // true after the manager sets a temporary password
    private String plates;              // license plates with commas, like "ABC123,XYZ789"

    // constructor
    public User(String username, String role, String salt, String hash, int failedAttempts,
                long lockedUntil, boolean mustChangePassword, String plates) {
        this.username = username;
        this.role = role;
        this.salt = salt;
        this.hash = hash;
        this.failedAttempts = failedAttempts;
        this.lockedUntil = lockedUntil;
        this.mustChangePassword = mustChangePassword;
        this.plates = plates;
    }

    // ---------- getters ----------

    public String getUsername() { return username; }

    public String getRole() { return role; }

    public String getSalt() { return salt; }

    public String getHash() { return hash; }

    public int getFailedAttempts() { return failedAttempts; }

    public long getLockedUntil() { return lockedUntil; }

    public boolean isMustChangePassword() { return mustChangePassword; }

    public String getPlates() { return plates; }

    // ---------- setters ----------

    public void setCredentials(String salt, String hash) {
        this.salt = salt;
        this.hash = hash;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public void setLockedUntil(long lockedUntil) {
        this.lockedUntil = lockedUntil;
    }

    public void setMustChangePassword(boolean value) {
        this.mustChangePassword = value;
    }

    // ---------- other methods ----------

    // is the account still locked?
    public boolean isLocked() {
        long now = System.currentTimeMillis();
        return now < lockedUntil;
    }

    // remove the lock and reset the failed attempts
    public void unlock() {
        failedAttempts = 0;
        lockedUntil = 0;
    }

    // the role name we show on the screen
    public String roleLabel() {
        if (role.equals(ADMIN)) {
            return "Workshop Manager";
        }
        if (role.equals(STAFF)) {
            return "Mechanic / Front Desk";
        }
        return "Customer";
    }

    // does this customer own this license plate?
    public boolean ownsPlate(String plate) {
        if (plates.equals("")) {
            return false;
        }

        String[] plateList = plates.split(",");
        for (String p : plateList) {
            if (p.equals(plate)) {
                return true;
            }
        }
        return false;
    }

    // turns the user into one line of text to save in the file
    public String toLine() {
        String platesText = plates;
        if (plates.equals("")) {
            platesText = "-";   // "-" means no plates
        }

        return username + "|" + role + "|" + salt + "|" + hash + "|" + failedAttempts + "|"
                + lockedUntil + "|" + mustChangePassword + "|" + platesText;
    }

    // turns a saved line back into a user (the opposite of toLine)
    public static User fromLine(String line) {
        // split at every | (we write \\| because | is a special character)
        String[] parts = line.split("\\|");

        // a good line has exactly 8 parts
        if (parts.length != 8) {
            throw new IllegalArgumentException("damaged user record");
        }

        String username = parts[0];
        String role = parts[1];
        String salt = parts[2];
        String hash = parts[3];

        // the role must be one of the three roles
        boolean roleIsValid = role.equals(ADMIN) || role.equals(STAFF) || role.equals(CUSTOMER);
        if (!roleIsValid) {
            throw new IllegalArgumentException("unknown role");
        }

        // turn the text into numbers and true/false
        int failedAttempts = Integer.parseInt(parts[4]);
        long lockedUntil = Long.parseLong(parts[5]);
        boolean mustChange = Boolean.parseBoolean(parts[6]);

        // "-" in the file means no plates
        String plates = parts[7];
        if (plates.equals("-")) {
            plates = "";
        }

        return new User(username, role, salt, hash, failedAttempts, lockedUntil, mustChange, plates);
    }
}
