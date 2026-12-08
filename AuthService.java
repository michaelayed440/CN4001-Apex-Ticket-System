public class AuthService {
    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_MILLIS = 15L * 60 * 1000;

    public static User findUser(String username) {
        return DataStore.users.stream().filter(u -> u.getUsername().equalsIgnoreCase(username)).findFirst().orElse(null);
    }

    public static User newUser(String username, String role, String password, String plates, boolean mustChange) {
        User user = new User(username, role, "", "", 0, 0L, mustChange, plates);
        applyPassword(user, password, mustChange);
        return user;
    }

    public static void applyPassword(User user, String newPassword, boolean mustChange) {
        String salt = Security.newSalt();
        user.setCredentials(salt, Security.hashPassword(newPassword, salt));
        user.setMustChangePassword(mustChange);
        user.unlock();
    }

    public static void firstRunSetup() {
        Ui.title("First-time setup");
        System.out.println("No accounts exist yet. Create the Workshop Manager (admin) account.");
        String username = InputHelper.readUsername("Choose a username: ");
        DataStore.users.add(newUser(username, User.ADMIN, readNewPassword(username), "", false));
        DataStore.saveUsers();
        DataStore.audit(username, "FIRST_RUN_SETUP", "Workshop Manager account created");
        System.out.println("Account created. You can now log in.");
    }

    public static String readNewPassword(String username) {
        while (true) {
            String first = InputHelper.readPassword("New password: ");
            String problem = Security.passwordProblem(first, username);
            if (problem != null) System.out.println(problem);
            else if (first.equals(InputHelper.readPassword("Repeat the password: "))) return first;
            else System.out.println("The two passwords do not match. Please try again.");
        }
    }

    public static User login() {
        Ui.title("Login");
        int fails = 0;
        while (fails < MAX_ATTEMPTS) {
            String username = InputHelper.readLine("Username: ");
            String password = InputHelper.readPassword("Password: ");
            User user = findUser(username);
            if (user == null || user.isLocked()) {
                Security.fakeVerify(password);
            } else if (Security.verify(password, user.getSalt(), user.getHash())) {
                user.setFailedAttempts(0);
                DataStore.saveUsers();
                DataStore.audit(user.getUsername(), "LOGIN_OK", user.getRole());
                System.out.println("Welcome, " + user.getUsername() + " (" + user.roleLabel() + ").");
                return user;
            } else {
                user.setFailedAttempts(user.getFailedAttempts() + 1);
                if (user.getFailedAttempts() >= MAX_ATTEMPTS) {
                    user.setLockedUntil(System.currentTimeMillis() + LOCK_MILLIS);
                    user.setFailedAttempts(0);
                    DataStore.audit(user.getUsername(), "ACCOUNT_LOCKED", "3 wrong passwords");
                }
                DataStore.saveUsers();
            }
            fails++;
            DataStore.audit(user == null ? "-" : user.getUsername(), "LOGIN_FAILED",
                    user == null ? "unknown username" : "wrong password or locked");
            System.out.println("Login failed: wrong username or password, or the account is locked.");
            if (fails < MAX_ATTEMPTS) System.out.println("Attempts left on this terminal: " + (MAX_ATTEMPTS - fails));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        DataStore.audit("-", "TERMINAL_LOCKED", "3 failed logins");
        System.out.println("\nToo many failed attempts. This terminal is now LOCKED.");
        System.out.println("Please ask the Workshop Manager for help.");
        return null;
    }

    public static void forcePasswordChange(User user) {
        Ui.title("Choose a new password");
        System.out.println("Your password was set by the Workshop Manager. Please choose your own now.");
        choosePassword(user, "first login");
    }

    public static void changeOwnPassword(User user) {
        Ui.title("Change password");
        boolean verified = false;
        for (int i = 0; i < MAX_ATTEMPTS && !verified; i++) {
            verified = Security.verify(InputHelper.readPassword("Current password: "), user.getSalt(), user.getHash());
            if (!verified) System.out.println("That password is not correct.");
        }
        if (!verified) {
            DataStore.audit(user.getUsername(), "PASSWORD_CHANGE_FAILED", "wrong current password");
            System.out.println("Password was not changed.");
            return;
        }
        choosePassword(user, "by the user");
    }

    private static void choosePassword(User user, String reason) {
        while (true) {
            String candidate = readNewPassword(user.getUsername());
            if (!Security.verify(candidate, user.getSalt(), user.getHash())) {
                applyPassword(user, candidate, false);
                DataStore.saveUsers();
                DataStore.audit(user.getUsername(), "PASSWORD_CHANGED", reason);
                System.out.println("Password changed.");
                return;
            }
            System.out.println("The new password must be different from the current one.");
        }
    }
}
