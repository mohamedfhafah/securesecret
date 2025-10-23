package fr.univ_amu.fr.formation.m1info.secapp;

/**
 * Check plain password
 */
public class PlainCheck {

    /**
     * The password
     */
    private final String password;

    /**
     * Constructor
     * @param password the secret password
     */
    public PlainCheck(String password) {
        if (password == null ) {
            password = "";
        }
        this.password = password;
    }

    /**
     * Check the password
     * @param password the password to check
     * @return true if OK, false otherwise
     */
    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

}
