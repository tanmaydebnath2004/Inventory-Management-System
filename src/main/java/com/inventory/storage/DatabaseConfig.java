package com.inventory.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Properties;

/**
 * DatabaseConfig – loads MySQL connection settings from db.properties.
 *
 * File location (searched in order):
 *   1. ~/.inventory_app/db.properties   (user override – preferred)
 *   2. classpath:/com/inventory/db.properties (bundled default)
 *
 * Edit db.properties to match your local MySQL installation.
 */
public class DatabaseConfig {

    // ── Property keys ────────────────────────────────────────────────────────
    public static final String KEY_URL      = "db.url";
    public static final String KEY_USER     = "db.user";
    public static final String KEY_PASSWORD = "db.password";
    public static final String KEY_DRIVER   = "db.driver";

    // ── Defaults ─────────────────────────────────────────────────────────────
    private static final String DEFAULT_URL      = "jdbc:mysql://localhost:3306/inventory_ms?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USER     = "root";
    private static final String DEFAULT_PASSWORD = "@Tanmay2004";
    private static final String DEFAULT_DRIVER   = "com.mysql.cj.jdbc.Driver";

    // ── User-override config path ─────────────────────────────────────────────
    private static final String USER_CONFIG =
            System.getProperty("user.home") + File.separator
            + ".inventory_app" + File.separator + "db.properties";

    // ── Loaded properties ─────────────────────────────────────────────────────
    private static final Properties props = new Properties();

    static {
        loadProperties();
    }

    // ── Loader ───────────────────────────────────────────────────────────────

    private static void loadProperties() {
        // Try user-level override first
        File userFile = new File(USER_CONFIG);
        if (userFile.exists()) {
            try (InputStream is = new FileInputStream(userFile)) {
                props.load(is);
                System.out.println("[DB Config] Loaded from: " + USER_CONFIG);
                return;
            } catch (IOException e) {
                System.err.println("[DB Config] Could not read user config: " + e.getMessage());
            }
        }

        // Fall back to bundled classpath default
        try (InputStream is = DatabaseConfig.class
                .getResourceAsStream("/com/inventory/db.properties")) {
            if (is != null) {
                props.load(is);
                System.out.println("[DB Config] Loaded bundled db.properties.");
            } else {
                System.out.println("[DB Config] No db.properties found – using hardcoded defaults.");
            }
        } catch (IOException e) {
            System.err.println("[DB Config] Failed to load bundled properties: " + e.getMessage());
        }
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public static String getUrl()      { return props.getProperty(KEY_URL,      DEFAULT_URL); }
    public static String getUser()     { return props.getProperty(KEY_USER,     DEFAULT_USER); }
    public static String getPassword() { return props.getProperty(KEY_PASSWORD, DEFAULT_PASSWORD); }
    public static String getDriver()   { return props.getProperty(KEY_DRIVER,   DEFAULT_DRIVER); }

    /**
     * Writes a fresh db.properties to the user's config directory.
     * Called the first time the app runs so the user has a file to edit.
     */
    public static void writeDefaultConfigIfMissing() {
        File dir = new File(System.getProperty("user.home") + File.separator + ".inventory_app");
        dir.mkdirs();
        File cfg = new File(USER_CONFIG);
        if (cfg.exists()) return;

        try (PrintWriter pw = new PrintWriter(new FileWriter(cfg))) {
            pw.println("# Inventory MS – MySQL connection settings");
            pw.println("# Edit this file, then restart the application.");
            pw.println();
            pw.println("db.url      = " + DEFAULT_URL);
            pw.println("db.user     = " + DEFAULT_USER);
            pw.println("db.password = " + DEFAULT_PASSWORD);
            pw.println("db.driver   = " + DEFAULT_DRIVER);
            System.out.println("[DB Config] Wrote default config to: " + USER_CONFIG);
        } catch (IOException e) {
            System.err.println("[DB Config] Could not write default config: " + e.getMessage());
        }
    }
}
