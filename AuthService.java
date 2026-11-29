// AuthService: login, lockout and passwords.
//
// Lockout rules:
//  - 3 failed logins on one terminal: the terminal locks and the program closes.
//  - 3 wrong passwords on one account: the account is locked for 15 minutes
//    (or until the Workshop Manager resets its password), even after a restart.
public class AuthService {

    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_MILLIS = 15 * 60 * 1000;   // 15 minutes

    // Finds a user by username. Returns null if there is none.
    public static User findUser(String username) {
        for (User u : DataStore.users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    // Creates a new user with a freshly hashed password.
    public static User newUser(String username, String role, String password, String plates, boolean mustChange) {
        String salt = Security.newSalt();
        String hash = Security.hashPassword(password, salt);
        return new User(username, role, salt, hash, 0, 0L, mustChange, plates);
    }

    // Sets a new password and clears any lockout.
    public static void applyPassword(User user, String newPassword, boolean mustChange) {
        String salt = Security.newSalt();
        String hash = Security.hashPassword(newPassword, salt);
        user.setCredentials(salt, hash);
        user.setMustChangePassword(mustChange);
        user.unlock();
    }

    // Very first start: no accounts exist yet, so we create the Workshop Manager.
    public static void firstRunSetup() {
        Ui.title("First-time setup");
        System.out.println("No accounts exist yet. Create the Workshop Manager (admin) account.");

        String username = InputHelper.readUsername("Choose a username: ");
        String password = readNewPassword(username);

        DataStore.users.add(newUser(username, User.ADMIN, password, "", false));
        DataStore.saveUsers();
        DataStore.audit(username, "FIRST_RUN_SETUP", "Workshop Manager account created");
        System.out.println("Account created. You can now log in.");
    }

    // Returns the logged-in user, or null if the terminal was locked.
    public static User login() {
        Ui.title("Login");
        User loggedIn = null;
        int failedLogins = 0;

        while (loggedIn == null && failedLogins < MAX_ATTEMPTS) {
            String username = InputHelper.readLine("Username: ");
            String password = InputHelper.readPassword("Password: ");
            User user = findUser(username);

            if (user == null) {
                // Unknown username. The fake check takes as long as a real one.
                Security.fakeVerify(password);
                DataStore.audit("-", "LOGIN_FAILED", "unknown username");
            } else if (user.isLocked()) {
                // Locked account: the password is not even checked.
                Security.fakeVerify(password);
                DataStore.audit(user.getUsername(), "LOGIN_FAILED", "wrong password or locked");
            } else if (Security.verify(password, user.getSalt(), user.getHash())) {
                // Correct password.
                user.setFailedAttempts(0);
                DataStore.saveUsers();
                DataStore.audit(user.getUsername(), "LOGIN_OK", user.getRole());
                System.out.println("Welcome, " + user.getUsername() + " (" + user.roleLabel() + ").");
                loggedIn = user;
            } else {
                // Wrong password.
                countWrongPassword(user);
                DataStore.audit(user.getUsername(), "LOGIN_FAILED", "wrong password or locked");
            }

            // The login failed (same message every time, so it never shows what was wrong).
            if (loggedIn == null) {
                failedLogins++;
                System.out.println("Login failed: wrong username or password, or the account is locked.");
                if (failedLogins < MAX_ATTEMPTS) {
                    int attemptsLeft = MAX_ATTEMPTS - failedLogins;
                    System.out.println("Attempts left on this terminal: " + attemptsLeft);
                }
                pause(1000);   // slows down password guessing
            }
        }

        // Still not logged in after 3 tries: lock the terminal.
        if (loggedIn == null) {
            DataStore.audit("-", "TERMINAL_LOCKED", "3 failed logins");
            System.out.println();
            System.out.println("Too many failed attempts. This terminal is now LOCKED.");
            System.out.println("Please ask the Workshop Manager for help.");
        }
        return loggedIn;
    }

    // Counts one wrong password. After 3 the account is locked for 15 minutes.
    private static void countWrongPassword(User user) {
        int fails = user.getFailedAttempts() + 1;
        user.setFailedAttempts(fails);

        if (fails >= MAX_ATTEMPTS) {
            user.setLockedUntil(System.currentTimeMillis() + LOCK_MILLIS);
            user.setFailedAttempts(0);
            DataStore.audit(user.getUsername(), "ACCOUNT_LOCKED", "3 wrong passwords");
        }
        DataStore.saveUsers();
    }

    // First login after the manager set a temporary password.
    public static void forcePasswordChange(User user) {
        Ui.title("Choose a new password");
        System.out.println("Your password was set by the Workshop Manager. Please choose your own now.");

        String newPassword = readDifferentPassword(user);
        applyPassword(user, newPassword, false);
        DataStore.saveUsers();
        DataStore.audit(user.getUsername(), "PASSWORD_CHANGED", "first login");
        System.out.println("Password changed.");
    }

    // Menu option: change my own password (the current password is needed).
    public static void changeOwnPassword(User user) {
        Ui.title("Change password");
        boolean verified = false;
        int tries = 0;

        while (!verified && tries < MAX_ATTEMPTS) {
            String current = InputHelper.readPassword("Current password: ");
            if (Security.verify(current, user.getSalt(), user.getHash())) {
                verified = true;
            } else {
                tries++;
                System.out.println("That password is not correct.");
            }
        }

        if (verified) {
            String newPassword = readDifferentPassword(user);
            applyPassword(user, newPassword, false);
            DataStore.saveUsers();
            DataStore.audit(user.getUsername(), "PASSWORD_CHANGED", "by the user");
            System.out.println("Password changed.");
        } else {
            DataStore.audit(user.getUsername(), "PASSWORD_CHANGE_FAILED", "wrong current password");
            System.out.println("Password was not changed.");
        }
    }

    // Asks for a new password that follows the rules and is different from the current one.
    private static String readDifferentPassword(User user) {
        String newPassword = "";
        boolean done = false;

        while (!done) {
            String candidate = readNewPassword(user.getUsername());
            if (Security.verify(candidate, user.getSalt(), user.getHash())) {
                System.out.println("The new password must be different from the current one.");
            } else {
                newPassword = candidate;
                done = true;
            }
        }
        return newPassword;
    }

    // Asks for a new password twice and checks it against the password rules.
    public static String readNewPassword(String username) {
        String newPassword = "";
        boolean done = false;

        while (!done) {
            String first = InputHelper.readPassword("New password: ");
            String problem = Security.passwordProblem(first, username);

            if (problem != null) {
                System.out.println(problem);
            } else {
                String second = InputHelper.readPassword("Repeat the password: ");
                if (first.equals(second)) {
                    newPassword = first;
                    done = true;
                } else {
                    System.out.println("The two passwords do not match. Please try again.");
                }
            }
        }
        return newPassword;
    }

    // Waits for some milliseconds.
    private static void pause(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            // nothing to do here
        }
    }
}
