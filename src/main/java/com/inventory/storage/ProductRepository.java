package com.inventory.storage;

import com.inventory.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ProductRepository – single source of truth for inventory data.
 *
 * Strategy (chosen at startup in Main.java):
 *   ┌─ MySQL available? ──► All reads/writes go to ProductDAO (MySQL).
 *   └─ MySQL unavailable? ► Falls back to in-memory list + FileStorageUtil.
 *
 * Controllers call this class exclusively – they never know which backend
 * is active. This is the "Repository Pattern" and satisfies the MVC contract.
 */
public class ProductRepository {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static ProductRepository instance;

    public static ProductRepository getInstance() {
        if (instance == null) instance = new ProductRepository();
        return instance;
    }

    // ── Backend selection ─────────────────────────────────────────────────────
    private final boolean  mysqlMode;
    private final ProductDAO dao;

    /** In-memory list used only when MySQL is unavailable (file fallback). */
    private final List<Product> cache;

    private ProductRepository() {
        mysqlMode = DatabaseConnection.isAvailable();
        dao       = mysqlMode ? new ProductDAO() : null;

        if (mysqlMode) {
            cache = new ArrayList<>();   // unused in MySQL mode
            System.out.println("[Repository] Using MySQL backend.");
        } else {
            cache = new ArrayList<>(FileStorageUtil.loadProducts());
            System.out.println("[Repository] Using file-storage fallback.");
        }
    }

    /** Resets the singleton so a new backend can be chosen (used in tests). */
    public static void reset() { instance = null; }

    // ═════════════════════════════════════════════════════════════════════════
    //  CRUD – delegates to DAO or in-memory cache
    // ═════════════════════════════════════════════════════════════════════════

    public List<Product> getAllProducts() {
        return mysqlMode ? dao.findAll() : new ArrayList<>(cache);
    }

    public Optional<Product> findById(String id) {
        if (mysqlMode) return dao.findById(id);
        return cache.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst();
    }

    public boolean existsById(String id) {
        return findById(id).isPresent();
    }

    /**
     * Adds a new product.
     * @return false if a product with the same ID already exists.
     */
    public boolean addProduct(Product product) {
        if (mysqlMode) {
            return dao.insert(product);
        } else {
            if (existsById(product.getId())) return false;
            cache.add(product);
            persist();
            return true;
        }
    }

    /**
     * Updates an existing product.
     * @return false if the ID was not found.
     */
    public boolean updateProduct(Product updated) {
        if (mysqlMode) {
            return dao.update(updated);
        } else {
            for (int i = 0; i < cache.size(); i++) {
                if (cache.get(i).getId().equalsIgnoreCase(updated.getId())) {
                    cache.set(i, updated);
                    persist();
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Deletes a product by ID.
     * @return false if the product was not found.
     */
    public boolean deleteProduct(String id) {
        if (mysqlMode) {
            return dao.delete(id);
        } else {
            boolean removed = cache.removeIf(p -> p.getId().equalsIgnoreCase(id));
            if (removed) persist();
            return removed;
        }
    }

    // ── Search & filter ───────────────────────────────────────────────────────

    public List<Product> search(String query) {
        if (query == null || query.isBlank()) return getAllProducts();
        if (mysqlMode) return dao.search(query);

        String q = query.toLowerCase();
        return cache.stream()
                .filter(p -> p.getId().toLowerCase().contains(q)
                          || p.getName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Product> getLowStockProducts() {
        if (mysqlMode) return dao.findLowStock();
        return cache.stream().filter(Product::isLowStock).collect(Collectors.toList());
    }

    // ── Aggregates ────────────────────────────────────────────────────────────

    public int getTotalProductCount() {
        if (mysqlMode) return dao.getTotalProductCount();
        return cache.size();
    }

    public double getTotalInventoryValue() {
        if (mysqlMode) return dao.getTotalInventoryValue();
        return cache.stream().mapToDouble(Product::getTotalValue).sum();
    }

    public int getTotalUnits() {
        if (mysqlMode) return dao.getTotalUnits();
        return cache.stream().mapToInt(Product::getQuantity).sum();
    }

    public int getLowStockCount() {
        if (mysqlMode) return dao.getLowStockCount();
        return (int) cache.stream().filter(Product::isLowStock).count();
    }

    // ── Util ──────────────────────────────────────────────────────────────────

    /** True when the app is connected to MySQL. */
    public boolean isMysqlMode() { return mysqlMode; }

    /** Flushes in-memory cache to file (no-op in MySQL mode). */
    public void persist() {
        if (!mysqlMode) FileStorageUtil.saveProducts(cache);
    }

    /** Alias kept for backward-compat with older controller calls. */
    public void save() { persist(); }
}
