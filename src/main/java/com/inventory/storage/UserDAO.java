package com.inventory.storage;

import com.inventory.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * UserDAO – Data Access Object for the users table.
 *
 * Handles login authentication and user management against MySQL.
 */
public class UserDAO {

    /**
     * Validates credentials against the database.
     *
     * @return Optional containing the matching User, or empty if not found.
     */
    public Optional<User> authenticate(String username, String password) {
        // NOTE: In production, hash the password with BCrypt before comparing.
        //       Here we compare plain text to match the seeded demo data.
        String sql = "SELECT username, password_hash FROM users WHERE username = ? AND password_hash = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User(rs.getString("username"), rs.getString("password_hash"));
                    updateLastLogin(username, con);
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] authenticate failed: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Returns all users (admin use).
     */
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT username, password_hash FROM users ORDER BY username";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new User(rs.getString("username"), rs.getString("password_hash")));
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] findAll failed: " + e.getMessage());
        }
        return list;
    }

    /**
     * Inserts a new user account.
     *
     * @return true on success.
     */
    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            return ps.executeUpdate() == 1;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println("[UserDAO] Duplicate username: " + user.getUsername());
            return false;
        } catch (SQLException e) {
            System.err.println("[UserDAO] insert failed: " + e.getMessage());
            return false;
        }
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    /** Stamps last_login = NOW() for the given username. */
    private void updateLastLogin(String username, Connection con) {
        String sql = "UPDATE users SET last_login = NOW() WHERE username = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[UserDAO] updateLastLogin failed: " + e.getMessage());
        }
    }
}
