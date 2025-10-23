package fr.univ_amu.fr.formation.m1info.secapp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Hash password check
 */
public class HashCheck {

    /**
     * The SHA hash of the password
     */
    private final byte[] hashPassword;

    /**
     * Constructor
     * @param password the plain password (default to empty string)
     * @param base64 true if password is already hash and encoded into base64
     */
    public HashCheck(String password, boolean base64) {
        if (password == null) {
            password = "";
        }

        if (base64) {
            this.hashPassword = decodeHash(password);
        } else {
            MessageDigest digest = getDigestMethod();
            digest.update(password.getBytes(StandardCharsets.UTF_8));
            this.hashPassword = digest.digest();
        }
    }

    /**
     * Compare password with hash (naive version)
     * @param password the password to check
     * @return true if equals false else
     */
    public boolean checkPassword(String password) {
        if (password == null) {
            password = "";
        }

        MessageDigest digest = getDigestMethod();
        digest.update(password.getBytes(StandardCharsets.UTF_8));
        byte[] computedHash = digest.digest();

        return this.hashPassword != null && MessageDigest.isEqual(this.hashPassword, computedHash);
    }

    /**
     * Build the digest method for computing hash
     * @return the digest method
     */
    private static MessageDigest getDigestMethod () {
        try {
            return MessageDigest.getInstance("SHA-512");
        } catch (NoSuchAlgorithmException e) {
            try {
                return MessageDigest.getInstance("SHA-256");
            } catch (NoSuchAlgorithmException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    /**
     * Get the base64 encoding of the hash
     * @return the hash in base64
     */
    public String getBase64Hash () {
        if (this.hashPassword == null) {
            return null;
        }
        return Base64.getEncoder().encodeToString(this.hashPassword);
    }

    /**
     * Reconstruct hash from base64
     * @param hashedPassword the hash of the password
     * @return the decoded hash
     */
    private byte[] decodeHash(String hashedPassword) {
        try {
            return Base64.getDecoder().decode(hashedPassword);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid base64 hash", e);
        }
    }

}
