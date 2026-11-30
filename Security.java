import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Security {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERATIONS = 120000;   
    private static final int HASH_BITS = 256;       

    public static String newSalt() {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    public static String hashPassword(String password, String salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), ITERATIONS, HASH_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(factory.generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }

    public static boolean verify(String password, String salt, String expectedHash) {
        byte[] actual = hashPassword(password, salt).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actual, expectedHash.getBytes(StandardCharsets.UTF_8));
    }

    public static void fakeVerify(String password) {
        hashPassword(password, newSalt());
    }

    public static String passwordProblem(String password, String username) {
        if (password.length() < 8 || password.length() > 64) {
            return "Password must be between 8 and 64 characters long.";
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            hasUpper |= Character.isUpperCase(c);
            hasLower |= Character.isLowerCase(c);
            hasDigit |= Character.isDigit(c);
        }
        if (!hasUpper || !hasLower || !hasDigit) {
            return "Password needs an uppercase letter, a lowercase letter and a number.";
        }

        if (!username.isEmpty() && password.toLowerCase().contains(username.toLowerCase())) {
            return "Password must not contain the username.";
        }
        return null;
    }
}