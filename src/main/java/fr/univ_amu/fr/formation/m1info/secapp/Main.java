package fr.univ_amu.fr.formation.m1info.secapp;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

public class Main {

    public static void checkingPassword (String password) {
        System.out.println("Checking password");
        PlainCheck pc = new PlainCheck("mypassword");
        if (pc.checkPassword(password)) {
            System.out.println("Password OK");
        }
        else {
            System.out.println("Password NOT OK");
        }
    }

    public static void checkingFromFile (String filename) {
        try (FileInputStream fis = new FileInputStream(filename)) {
            // A compléter lors de l'EXERCICE 3
            // checkingPassword(password);
        }
        catch (FileNotFoundException e) {
            System.err.println("File not found");
        }
        catch (IOException e) {
            System.err.println("I/O Error");
        }
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java Main <password>");
            return;
        }
        checkingPassword(args[0]);
    }
}
