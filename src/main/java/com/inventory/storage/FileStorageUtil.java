package com.inventory.storage;

import com.inventory.model.Product;
import com.inventory.model.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * FileStorageUtil – handles all local file I/O via Java Serialization.
 *
 * Data files are stored in the user's home directory under  ~/.inventory_app/
 *   products.dat  – serialized List<Product>
 *   users.dat     – serialized List<User>
 */
public class FileStorageUtil {

    // ── Storage directory & file paths ──────────────────────────────────────
    private static final String DATA_DIR      = System.getProperty("user.home") + File.separator + ".inventory_app";
    private static final String PRODUCTS_FILE = DATA_DIR + File.separator + "products.dat";
    private static final String USERS_FILE    = DATA_DIR + File.separator + "users.dat";

    // ── Static initializer – ensure directory exists ────────────────────────
    static {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PRODUCT  OPERATIONS
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Saves the entire product list to disk (overwrites existing file).
     *
     * @param products List of Product objects to persist.
     */
    @SuppressWarnings("unchecked")
    public static void saveProducts(List<Product> products) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(PRODUCTS_FILE)))) {
            oos.writeObject(products);
        } catch (IOException e) {
            System.err.println("[Storage] Failed to save products: " + e.getMessage());
        }
    }

    /**
     * Loads the product list from disk.
     *
     * @return Loaded list, or empty list if file doesn't exist / is corrupt.
     */
    @SuppressWarnings("unchecked")
    public static List<Product> loadProducts() {
        File file = new File(PRODUCTS_FILE);
        if (!file.exists()) return new ArrayList<>();

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            return (List<Product>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Storage] Failed to load products: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  USER  OPERATIONS
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Saves all users to disk.
     */
    public static void saveUsers(List<User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(USERS_FILE)))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.err.println("[Storage] Failed to save users: " + e.getMessage());
        }
    }

    /**
     * Loads users from disk. Creates a default admin account if none exist.
     */
    @SuppressWarnings("unchecked")
    public static List<User> loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            // Bootstrap default admin credentials
            List<User> defaults = new ArrayList<>();
            defaults.add(new User("admin", "admin123"));
            saveUsers(defaults);
            return defaults;
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            return (List<User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Storage] Failed to load users: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ── Utility ─────────────────────────────────────────────────────────────

    /** Returns the directory where data files are stored (for display). */
    public static String getDataDirectory() { return DATA_DIR; }
}
