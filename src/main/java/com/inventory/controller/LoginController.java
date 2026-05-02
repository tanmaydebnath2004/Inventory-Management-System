package com.inventory.controller;

import com.inventory.model.User;
import com.inventory.storage.DatabaseConnection;
import com.inventory.storage.FileStorageUtil;
import com.inventory.storage.UserDAO;
import com.inventory.util.AlertUtil;
import com.inventory.util.NavigationManager;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

/**
 * LoginController – validates credentials against MySQL (preferred)
 * or the local .dat file (fallback when MySQL is unavailable).
 */
public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         storageIndicator;   // shows which backend is active

    @FXML
    public void initialize() {
        if (DatabaseConnection.isAvailable()) {
            storageIndicator.setText("🟢  Connected to MySQL");
            storageIndicator.getStyleClass().add("success-label");
        } else {
            storageIndicator.setText("🟡  MySQL unavailable – using local file storage");
            storageIndicator.getStyleClass().add("warning-label");
        }
    }

    // ── Actions ──────────────────────────────────────────────────────────────

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            AlertUtil.error("Login Failed", "Please enter both username and password.");
            return;
        }

        boolean authenticated = DatabaseConnection.isAvailable()
                ? authenticateMySQL(username, password)
                : authenticateFile(username, password);

        if (authenticated) {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            NavigationManager.navigateTo(stage, NavigationManager.DASHBOARD);
        } else {
            AlertUtil.error("Login Failed",
                    "Invalid username or password.\n\nDefault credentials: admin / admin123");
            passwordField.clear();
        }
    }

    @FXML
    private void handleClear() {
        usernameField.clear();
        passwordField.clear();
        usernameField.requestFocus();
    }

    // ── Auth backends ─────────────────────────────────────────────────────────

    private boolean authenticateMySQL(String username, String password) {
        UserDAO dao = new UserDAO();
        Optional<User> user = dao.authenticate(username, password);
        return user.isPresent();
    }

    private boolean authenticateFile(String username, String password) {
        List<User> users = FileStorageUtil.loadUsers();
        return users.stream().anyMatch(u -> u.matches(username, password));
    }
}
