import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

// passwords are never saved as they are, only as a salted SHA-256 hash
// salt = random text added to the password, so two users with the same password get different hashes
public class PasswordHasher {

    static String newSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return toHex(salt);
    }

    static String hash(String password, String salt) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] result = sha.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return toHex(result);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 is missing in this Java", e);   // never happens in normal Java
        }
    }

    static boolean matches(String password, String salt, String savedHash) {
        return hash(password, salt).equals(savedHash);
    }

    // bytes -> text like "9f86d081..."
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
