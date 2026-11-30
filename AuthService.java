public class AuthService {

    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCK_MILLIS = 15 * 60 * 1000; 

    public static User findUser(String username) {
        for (User u : DataStore.users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public static User newUser(String username, String role, String password, String plates, boolean mustChange) {
        String salt = Security.newSalt();
        return new User(username, role, salt, Security.hashPassword(password, salt), 0, 0L, mustChange, plates);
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
        String password = readNewPassword(username);

        DataStore.users.add(newUser(username, User.ADMIN, password, "", false));
        DataStore.saveUsers();
        DataStore.audit(username, "FIRST_RUN_SETUP", "Workshop Manager account created");
        System.out.println("Account created. You can now log in.");
    }

    public static User login() {
        Ui.title("Login");

        for (int failed = 1; failed <= MAX_ATTEMPTS; failed++) {
            String username = InputHelper.readLine("Username: ");
            String password = InputHelper.readPassword("Password: ");
            User user = findUser(username);

            if (user == null) {
                Security.fakeVerify(password);   
                DataStore.audit("-", "LOGIN_FAILED", "unknown username");
            } else if (user.isLocked()) {
                Security.fakeVerify(password);   
                DataStore.audit(user.getUsername(), "LOGIN_FAILED", "account locked");
            } else if (Security.verify(password, user.getSalt(), user.getHash())) {
                user.setFailedAttempts(0);
                DataStore.saveUsers();
                DataStore.audit(user.getUsername(), "LOGIN_OK", user.getRole());
                System.out.println("Welcome, " + user.getUsername() + " (" + user.roleLabel() + ").");
                return user;
            } else {
                countWrongPassword(user);
                DataStore.audit(user.getUsername(), "LOGIN_FAILED", "wrong password");
            }

            System.out.println("Login failed: wrong username or password, or the account is locked.");
            if (failed < MAX_ATTEMPTS) {
                System.out.println("Attempts left on this terminal: " + (MAX_ATTEMPTS - failed));
            }
            pause(1000);  
        }

        DataStore.audit("-", "TERMINAL_LOCKED", "3 failed logins");
        System.out.println();
        System.out.println("Too many failed attempts. This terminal is now LOCKED.");
        System.out.println("Please ask the Workshop Manager for help.");
        return null;
    }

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

    public static void forcePasswordChange(User user) {
        Ui.title("Choose a new password");
        System.out.println("Your password was set by the Workshop Manager. Please choose your own now.");
        chooseNewPassword(user, "first login");
    }

    public static void changeOwnPassword(User user) {
        Ui.title("Change password");

        boolean verified = false;
        while (!verified && !user.isLocked()) {
            String current = InputHelper.readPassword("Current password: ");
            verified = Security.verify(current, user.getSalt(), user.getHash());
            if (!verified) {
                countWrongPassword(user);
                System.out.println("That password is not correct.");
            }
        }

        if (verified) {
            chooseNewPassword(user, "by the user");
        } else {
            DataStore.audit(user.getUsername(), "PASSWORD_CHANGE_FAILED", "wrong current password");
            System.out.println("Password was not changed. The account is now locked for 15 minutes.");
        }
    }

    private static void chooseNewPassword(User user, String reason) {
        applyPassword(user, readNewPassword(user.getUsername(), user), false);
        DataStore.saveUsers();
        DataStore.audit(user.getUsername(), "PASSWORD_CHANGED", reason);
        System.out.println("Password changed.");
    }

    public static String readNewPassword(String username) {
        return readNewPassword(username, null);
    }

    private static String readNewPassword(String username, User current) {
        while (true) {
            String first = InputHelper.readPassword("New password: ");
            String problem = Security.passwordProblem(first, username);

            if (problem == null && current != null && Security.verify(first, current.getSalt(), current.getHash())) {
                problem = "The new password must be different from the current one.";
            }

            if (problem != null) {
                System.out.println(problem);
            } else if (first.equals(InputHelper.readPassword("Repeat the password: "))) {
                return first;
            } else {
                System.out.println("The two passwords do not match. Please try again.");
            }
        }
    }

    private static void pause(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}