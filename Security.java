import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Security {
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String DUMMY_SALT = newSalt();

    public static String newSalt() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    public static String hashPassword(String password, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available");
        }
    }

    public static boolean verify(String password, String saltBase64, String expectedHash) {
        try {
            return MessageDigest.isEqual(hashPassword(password, saltBase64).getBytes(), expectedHash.getBytes());
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static void fakeVerify(String password) {
        hashPassword(password, DUMMY_SALT);
    }

    public static String passwordProblem(String password, String username) {
        if (password.length() < 8 || password.length() > 64)
            return "Password must be between 8 and 64 characters long.";
        if (!password.matches(".*\\p{Lu}.*") || !password.matches(".*\\p{Ll}.*") || !password.matches(".*\\p{Nd}.*"))
            return "Password needs an uppercase letter, a lowercase letter and a number.";
        if (password.toLowerCase().contains(username.toLowerCase()))
            return "Password must not contain the username.";
        return null;
    }
}
