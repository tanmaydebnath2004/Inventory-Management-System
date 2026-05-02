package com.inventory.storage;

import com.inventory.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ProductDAO – Data Access Object for the products table.
 *
 * Every method opens its own connection from the pool, executes a single
 * prepared statement, and closes everything via try-with-resources.
 * This keeps each operation atomic and leak-free.
 *
 * SQL targets the v_products VIEW for reads (so category name is already
 * resolved) and the products table directly for writes.
 */
public class ProductDAO {

    // ═════════════════════════════════════════════════════════════════════════
    //  READ operations
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns every product from the database.
     */
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, category, quantity, price FROM v_products ORDER BY name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ProductDAO] findAll failed: " + e.getMessage());
        }
        return list;
    }

    /**
     * Finds a single product by its ID. Returns Optional.empty() if not found.
     */
    public Optional<Product> findById(String id) {
        String sql = "SELECT id, name, category, quantity, price FROM v_products WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ProductDAO] findById failed: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Case-insensitive search by ID or name fragment.
     */
    public List<Product> search(String query) {
        List<Product> list = new ArrayList<>();
        String sql = """
                SELECT id, name, category, quantity, price
                FROM v_products
                WHERE id   LIKE CONCAT('%', ?, '%')
                   OR name LIKE CONCAT('%', ?, '%')
                ORDER BY name
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, query);
            ps.setString(2, query);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ProductDAO] search failed: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returns all products where quantity is below their low_stock_qty threshold.
     */
    public List<Product> findLowStock() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, category, quantity, price FROM v_low_stock";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("[ProductDAO] findLowStock failed: " + e.getMessage());
        }
        return list;
    }

    // ── Dashboard aggregates ──────────────────────────────────────────────────

    public int getTotalProductCount() {
        return queryInt("SELECT COUNT(*) FROM products");
    }

    public int getTotalUnits() {
        return queryInt("SELECT COALESCE(SUM(quantity), 0) FROM products");
    }

    public double getTotalInventoryValue() {
        return queryDouble("SELECT COALESCE(SUM(quantity * price), 0) FROM products");
    }

    public int getLowStockCount() {
        return queryInt("SELECT COUNT(*) FROM v_low_stock");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  WRITE operations
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Inserts a new product row.
     *
     * @return true on success, false if the ID already exists or insert fails.
     */
    public boolean insert(Product p) {
        // Resolve category name → category_id
        int catId = getCategoryId(p.getCategory());
        if (catId == -1) {
            System.err.println("[ProductDAO] Unknown category: " + p.getCategory());
            return false;
        }

        String sql = """
                INSERT INTO products (id, name, category_id, quantity, price)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getId());
            ps.setString(2, p.getName());
            ps.setInt   (3, catId);
            ps.setInt   (4, p.getQuantity());
            ps.setDouble(5, p.getPrice());

            return ps.executeUpdate() == 1;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println("[ProductDAO] Duplicate ID: " + p.getId());
            return false;
        } catch (SQLException e) {
            System.err.println("[ProductDAO] insert failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates name, category, quantity, and price for an existing product.
     *
     * @return true if exactly one row was updated.
     */
    public boolean update(Product p) {
        int catId = getCategoryId(p.getCategory());
        if (catId == -1) return false;

        String sql = """
                UPDATE products
                SET name        = ?,
                    category_id = ?,
                    quantity    = ?,
                    price       = ?
                WHERE id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setInt   (2, catId);
            ps.setInt   (3, p.getQuantity());
            ps.setDouble(4, p.getPrice());
            ps.setString(5, p.getId());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("[ProductDAO] update failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a product by its ID.
     *
     * @return true if a row was actually removed.
     */
    public boolean delete(String id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.err.println("[ProductDAO] delete failed: " + e.getMessage());
            return false;
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Helpers
    // ═════════════════════════════════════════════════════════════════════════

    /** Maps the current ResultSet row to a Product object. */
    private Product map(ResultSet rs) throws SQLException {
        return new Product(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getInt("quantity"),
            rs.getDouble("price")
        );
    }

    /** Resolves a category name to its primary key (-1 if not found). */
    private int getCategoryId(String categoryName) {
        String sql = "SELECT id FROM categories WHERE name = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, categoryName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("[ProductDAO] getCategoryId failed: " + e.getMessage());
        }
        return -1;
    }

    /** Convenience – runs a COUNT or SUM query that returns a single int. */
    private int queryInt(String sql) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[ProductDAO] queryInt failed: " + e.getMessage());
        }
        return 0;
    }

    /** Convenience – runs a SUM query that returns a single double. */
    private double queryDouble(String sql) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[ProductDAO] queryDouble failed: " + e.getMessage());
        }
        return 0.0;
    }
}
