import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// This class handles passwords.
public class Security {

    // Makes a random salt.
    // A salt is random text that gets mixed into the password.
    public static String newSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];            // 16 random bytes
        random.nextBytes(saltBytes);                // fill them with random values
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        return salt;
    }

    // Turns a password and a salt into a hash.
    public static String hashPassword(String password, String salt) {
        try {
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            char[] passwordChars = password.toCharArray();

            // 120000 = how many times the hash is repeated, 256 = size of the hash
            PBEKeySpec spec = new PBEKeySpec(passwordChars, saltBytes, 120000, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashBytes = factory.generateSecret(spec).getEncoded();

            String hash = Base64.getEncoder().encodeToString(hashBytes);
            return hash;
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is not available");
        }
    }

    // Checks if the typed password matches the saved hash.
    public static boolean verify(String password, String salt, String expectedHash) {
        String newHash = hashPassword(password, salt);
        return newHash.equals(expectedHash);
    }

    // Used when the username does not exist.
    // It does the same hashing work, so a wrong username
    // takes the same time as a wrong password.
    public static void fakeVerify(String password) {
        String randomSalt = newSalt();
        hashPassword(password, randomSalt);
    }

    // Returns a message saying what is wrong with the password.
    // Returns null if the password is fine.
    public static String passwordProblem(String password, String username) {

        // Check the length (8 to 64 characters)
        int length = password.length();
        if (length < 8 || length > 64) {
            return "Password must be between 8 and 64 characters long.";
        }

        // Look at every character and note what kinds we find
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }

        // We need all three kinds
        if (!hasUpper || !hasLower || !hasDigit) {
            return "Password needs an uppercase letter, a lowercase letter and a number.";
        }

        // The password must not contain the username (ignoring capital letters)
        String lowerPassword = password.toLowerCase();
        String lowerUsername = username.toLowerCase();
        if (lowerPassword.contains(lowerUsername)) {
            return "Password must not contain the username.";
        }

        // Nothing is wrong
        return null;
    }
}
