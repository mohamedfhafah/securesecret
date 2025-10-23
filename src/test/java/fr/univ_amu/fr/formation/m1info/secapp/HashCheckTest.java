package fr.univ_amu.fr.formation.m1info.secapp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HashCheckTest {

    @Test
    void checkPassword() {
        HashCheck hc = new HashCheck("mot de passe", false);
        assertTrue(hc.checkPassword("mot de passe"));
        assertFalse(hc.checkPassword("Mot de passe"));
        assertFalse(hc.checkPassword("autre chose"));
    }

    @Test
    void getHash() {
        HashCheck hc = new HashCheck("mot de passe", false);
        assertEquals("hiPzaSJi6xZwX7N5QtsPMMEcOFJH01wgqJzvtmoi3UQn2lzhW+bykTpLwXSJJ9/L/dgwSZ20Wjdx+y94QB0Hsg==", hc.getBase64Hash());
    }

    @Test
    void hashCheck() {
        HashCheck hc = new HashCheck("hiPzaSJi6xZwX7N5QtsPMMEcOFJH01wgqJzvtmoi3UQn2lzhW+bykTpLwXSJJ9/L/dgwSZ20Wjdx+y94QB0Hsg==", true);
        assertTrue(hc.checkPassword("mot de passe"));
        assertFalse(hc.checkPassword("Mot de passe"));
        assertFalse(hc.checkPassword("autre chose"));
    }
}