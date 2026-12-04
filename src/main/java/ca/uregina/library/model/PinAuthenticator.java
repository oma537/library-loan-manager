package ca.uregina.library.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Checks the librarian PIN (business rule R9, constraint C5).
 * Only a SHA-256 hash of the PIN is stored, never the PIN itself.
 */
public class PinAuthenticator {

    private final String storedHash;
    private boolean loggedIn;

    /** @param storedHash the SHA-256 hash of the librarian PIN, as hex text */
    public PinAuthenticator(String storedHash) {
        this.storedHash = storedHash;
    }

    /** Returns the SHA-256 hash of a PIN as lowercase hex text. */
    public static String hash(String pin) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(pin.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /** Logs the librarian in if the PIN is correct. Returns whether it was correct. */
    public boolean login(String pin) {
        loggedIn = pin != null && hash(pin).equals(storedHash);
        return loggedIn;
    }

    public void logout() {
        loggedIn = false;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
}
