package edu.ezip.ing1.pds.backend.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification using BCrypt.
 */
public class PasswordUtil {
    private static final int WORK_FACTOR = 12; // bcrypt cost factor

    /**
     * Generates a BCrypt hash for the given plain‑text password.
     *
     * @param plain the password in plain text (must not be null)
     * @return the BCrypt hash (including salt and cost factor)
     */
    public static String hash(String plain) {
        if (plain == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        return BCrypt.hashpw(plain, BCrypt.gensalt(WORK_FACTOR));
    }

    /**
     * Verifies a plain‑text password against a stored BCrypt hash.
     *
     * @param plain the password supplied by the user
     * @param hashed the stored BCrypt hash
     * @return true if the password matches the hash
     */
    public static boolean verify(String plain, String hashed) {
        if (plain == null || hashed == null) {
            return false;
        }
        return BCrypt.checkpw(plain, hashed);
    }
}
