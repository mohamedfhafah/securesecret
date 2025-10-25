package fr.univ_amu.fr.formation.m1info.secapp;

import io.github.jopenlibs.vault.Vault;
import io.github.jopenlibs.vault.VaultConfig;
import io.github.jopenlibs.vault.VaultException;
import io.github.jopenlibs.vault.response.LogicalResponse;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Map;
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

    public static void checkingFromFile (String filename, String candidatePassword) {
        if (candidatePassword == null) {
            candidatePassword = "";
        }

        try (FileInputStream fis = new FileInputStream(filename)) {
            Properties properties = new Properties();
            properties.load(fis);

            String hashedPassword = properties.getProperty("passwordHash");
            String plainPassword = properties.getProperty("password");

            if (hashedPassword != null) {
                System.out.println("Checking password from file (hash)");
                HashCheck hashCheck = new HashCheck(hashedPassword.trim(), true);
                if (hashCheck.checkPassword(candidatePassword)) {
                    System.out.println("Password OK");
                } else {
                    System.out.println("Password NOT OK");
                }
            } else if (plainPassword != null) {
                System.out.println("Checking password from file (plain)");
                PlainCheck plainCheck = new PlainCheck(plainPassword.trim());
                if (plainCheck.checkPassword(candidatePassword)) {
                    System.out.println("Password OK");
                } else {
                    System.out.println("Password NOT OK");
                }
            } else {
                System.err.println("No password or hash found in configuration");
            }
        }
        catch (FileNotFoundException e) {
            System.err.println("File not found");
        }
        catch (IOException e) {
            System.err.println("I/O Error");
        }
    }

    public static void checkingFromVault(String secretPath, String key, String candidatePassword) {
        if (candidatePassword == null) {
            candidatePassword = "";
        }

        String vaultAddress = System.getenv("VAULT_ADDR");
        String vaultToken = System.getenv("VAULT_TOKEN");

        if (vaultAddress == null || vaultToken == null) {
            System.err.println("Vault configuration missing: set VAULT_ADDR and VAULT_TOKEN environment variables.");
            return;
        }

        if (key == null || key.isEmpty()) {
            key = "passwordHash";
        }

        try {
            VaultConfig config = new VaultConfig()
                    .address(vaultAddress)
                    .token(vaultToken)
                    .engineVersion(2)
                    .openTimeout(5)
                    .readTimeout(5)
                    .build();

            Vault vault = Vault.create(config);
            LogicalResponse response = vault.logical().read(secretPath);
            if (response == null || response.getData() == null) {
                System.err.println("No data found at Vault path: " + secretPath);
                return;
            }

            String encodedHash = extractValue(response.getData(), key);
            if (encodedHash == null) {
                System.err.println("Key \"" + key + "\" not found in Vault secret.");
                return;
            }

            System.out.println("Checking password via Vault");
            HashCheck hashCheck = new HashCheck(encodedHash.trim(), true);
            if (hashCheck.checkPassword(candidatePassword)) {
                System.out.println("Password OK");
            } else {
                System.out.println("Password NOT OK");
            }
        } catch (VaultException e) {
            System.err.println("Vault error: " + e.getMessage());
        }
    }

    private static String extractValue(Map<String, ?> data, String key) {
        Object direct = data.get(key);
        if (direct instanceof String directString) {
            return directString;
        }
        if (direct != null) {
            return direct.toString();
        }

        Object nested = data.get("data");
        if (nested instanceof Map<?, ?> nestedMap) {
            Object nestedValue = nestedMap.get(key);
            if (nestedValue instanceof String nestedString) {
                return nestedString;
            }
            if (nestedValue != null) {
                return nestedValue.toString();
            }
        }

        return null;
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java Main <password> [config.properties | --vault <path> [key]]");
            return;
        }
        if (args.length == 1) {
            checkingPassword(args[0]);
        }
        else if (args.length >= 2) {
            if ("--vault".equals(args[1])) {
                if (args.length < 3) {
                    System.err.println("Usage: java Main <password> --vault <path> [key]");
                } else {
                    String secretPath = args[2];
                    String key = args.length >= 4 ? args[3] : "passwordHash";
                    checkingFromVault(secretPath, key, args[0]);
                }
            } else if (args.length == 2) {
                checkingFromFile(args[1], args[0]);
            } else {
                System.err.println("Usage: java Main <password> [config.properties | --vault <path> [key]]");
            }
        }
    }
}
