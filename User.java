public class User {

    public static final String ADMIN = "ADMIN";     
    public static final String STAFF = "STAFF";       
    public static final String CUSTOMER = "CUSTOMER"; 

    private String username;
    private String role;
    private String salt;
    private String hash;
    private int failedAttempts;         
    private long lockedUntil;           
    private boolean mustChangePassword; 
    private String plates;              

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

    public long getLockedUntil() { return lockedUntil; }

    public boolean isMustChangePassword() { return mustChangePassword; }

    public String getPlates() { return plates; }

    public void setCredentials(String salt, String hash) {
        this.salt = salt;
        this.hash = hash;
    }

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
        if (role.equals(ADMIN)) return "Workshop Manager";
        if (role.equals(STAFF)) return "Mechanic / Front Desk";
        return "Customer";
    }

    public boolean ownsPlate(String plate) {
        for (String p : plates.split(",")) {
            if (!p.isEmpty() && p.equals(plate)) {
                return true;
            }
        }
        return false;
    }

    public String toLine() {
        String platesText = plates.isEmpty() ? "-" : plates;   

        return username + "|" + role + "|" + salt + "|" + hash + "|" + failedAttempts + "|"
                + lockedUntil + "|" + mustChangePassword + "|" + platesText;
    }

    public static User fromLine(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 8) {
            throw new IllegalArgumentException("damaged user record");
        }

        String role = parts[1];
        if (!role.equals(ADMIN) && !role.equals(STAFF) && !role.equals(CUSTOMER)) {
            throw new IllegalArgumentException("unknown role");
        }

        String plates = parts[7].equals("-") ? "" : parts[7];   

        return new User(parts[0], role, parts[2], parts[3], Integer.parseInt(parts[4]),
                Long.parseLong(parts[5]), Boolean.parseBoolean(parts[6]), plates);
    }
}