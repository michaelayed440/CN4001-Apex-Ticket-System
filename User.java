public class User {
    public static final String ADMIN = "ADMIN";
    public static final String STAFF = "STAFF";
    public static final String CUSTOMER = "CUSTOMER";

    private final String username;
    private final String role;
    private String salt;
    private String hash;
    private int failedAttempts;
    private long lockedUntil;
    private boolean mustChangePassword;
    private final String plates;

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

    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getSalt() { return salt; }
    public String getHash() { return hash; }
    public int getFailedAttempts() { return failedAttempts; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public String getPlates() { return plates; }

    public void setCredentials(String salt, String hash) { this.salt = salt; this.hash = hash; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }
    public void setLockedUntil(long lockedUntil) { this.lockedUntil = lockedUntil; }
    public void setMustChangePassword(boolean value) { this.mustChangePassword = value; }

    public boolean isLocked() {
        return System.currentTimeMillis() < lockedUntil;
    }

    public void unlock() {
        failedAttempts = 0;
        lockedUntil = 0;
    }

    public String roleLabel() {
        return role.equals(ADMIN) ? "Workshop Manager" : role.equals(STAFF) ? "Mechanic / Front Desk" : "Customer";
    }

    public boolean ownsPlate(String plate) {
        return ("," + plates + ",").contains("," + plate + ",");
    }

    public String toLine() {
        return String.format("%s|%s|%s|%s|%s|%s|%s|%s", username, role, salt, hash, failedAttempts,
                lockedUntil, mustChangePassword, plates.isEmpty() ? "-" : plates);
    }

    public static User fromLine(String line) {
        String[] f = line.split("\\|", -1);
        if (f.length != 8) throw new IllegalArgumentException("damaged user record");
        if (!f[1].matches("ADMIN|STAFF|CUSTOMER")) throw new IllegalArgumentException("unknown role");
        return new User(f[0], f[1], f[2], f[3], Integer.parseInt(f[4]), Long.parseLong(f[5]),
                Boolean.parseBoolean(f[6]), f[7].equals("-") ? "" : f[7]);
    }
}
