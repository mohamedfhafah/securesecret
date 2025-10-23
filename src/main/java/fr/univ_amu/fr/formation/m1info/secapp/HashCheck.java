package fr.univ_amu.fr.formation.m1info.secapp;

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
        hashPassword = null;
        // A compléter lors de l'EXERCICE 2
    }

    /**
     * Compare password with hash (naive version)
     * @param password the password to check
     * @return true if equals false else
     */
    public boolean checkPassword(String password) {
        // A compléter lors de l'EXERCICE 2
        return false;
    }

    /**
     * Build the digest method for computing hash
     * @return the digest method
     */
    private static MessageDigest getDigestMethod () {
        // A compléter lors de l'EXERCICE 2
        return null;
    }

    /**
     * Get the base64 encoding of the hash
     * @return the hash in base64
     */
    public String getBase64Hash () {
        // A compléter lors de l'EXERCICE 2
        return null;
    }

    /**
     * Reconstruct hash from base64
     * @param hashedPassword the hash of the password
     * @return the decoded hash
     */
    private byte[] decodeHash(String hashedPassword) {
        // A compléter lors de l'EXERCICE 2
        return null;
    }

}
