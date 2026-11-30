import java.io.Serializable;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userID;
    private final String name;
    private final String username;
    private final String passwordHash;
    private final String salt;

    protected User(String userID, String name, String username, String password) {
        this.userID = userID;
        this.name = name;
        this.username = username;
        this.salt = randomSalt();
        this.passwordHash = hashPassword(password, salt);
    }

    private static String randomSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static String hashPassword(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                Base64.getDecoder().decode(salt),
                120000,
                256
            );

            byte[] hash = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

            spec.clearPassword();
            return Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing failed.", e);
        }
    }

    public String getUserID() {
        return userID;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public boolean checkPassword(String input) {
        if (input == null) return false;

        String hashedInput = hashPassword(input, salt);

        return MessageDigest.isEqual(
            passwordHash.getBytes(),
            hashedInput.getBytes()
        );
    }

    public abstract String getRole();
}
