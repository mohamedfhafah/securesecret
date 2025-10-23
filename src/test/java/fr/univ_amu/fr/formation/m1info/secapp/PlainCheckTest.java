package fr.univ_amu.fr.formation.m1info.secapp;

import static org.junit.jupiter.api.Assertions.*;

class PlainCheckTest {

    @org.junit.jupiter.api.Test
    void checkPassword() {
        PlainCheck pc = new PlainCheck("mot de passe");
        assertTrue(pc.checkPassword("mot de passe"));
        assertFalse(pc.checkPassword("autre chose"));
    }
}