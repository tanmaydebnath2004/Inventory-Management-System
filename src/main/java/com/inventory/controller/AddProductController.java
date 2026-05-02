package com.inventory.controller;

import com.inventory.model.Product;
import com.inventory.storage.ProductRepository;
import com.inventory.util.AlertUtil;
import com.inventory.util.NavigationManager;
import com.inventory.util.ValidationUtil;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * AddProductController – handles the Add Product form.
 */
public class AddProductController {

    @FXML private TextField   idField;
    @FXML private TextField   nameField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextField   quantityField;
    @FXML private TextField   priceField;
    @FXML private Label       feedbackLabel;

    private final ProductRepository repo = ProductRepository.getInstance();

    @FXML
    public void initialize() {
        // Populate category dropdown
        categoryCombo.getItems().addAll(
            "Electronics", "Clothing", "Food & Beverages",
            "Furniture", "Books", "Stationery", "Health & Beauty",
            "Sports", "Toys", "Other"
        );
        categoryCombo.setValue("Electronics");
    }

    // ── Form Actions ─────────────────────────────────────────────────────────

    @FXML
    private void handleAdd() {
        String id       = idField.getText().trim();
        String name     = nameField.getText().trim();
        String category = categoryCombo.getValue();
        String qtyStr   = quantityField.getText().trim();
        String priceStr = priceField.getText().trim();

        // Validate
        String error = ValidationUtil.validateAll(id, name, category, qtyStr, priceStr);
        if (error != null) {
            showFeedback(error, true);
            return;
        }

        // Check duplicate ID
        if (repo.existsById(id)) {
            showFeedback("A product with ID '" + id + "' already exists.", true);
            return;
        }

        // Create and persist
        Product product = new Product(id, name, category,
                Integer.parseInt(qtyStr), Double.parseDouble(priceStr));
        repo.addProduct(product);

        showFeedback("✔  Product '" + name + "' added successfully!", false);
        handleClear();
    }

    @FXML
    private void handleClear() {
        idField.clear();
        nameField.clear();
        categoryCombo.setValue("Electronics");
        quantityField.clear();
        priceField.clear();
        feedbackLabel.setText("");
        idField.requestFocus();
    }

    @FXML
    private void goBack() {
        Stage stage = (Stage) idField.getScene().getWindow();
        NavigationManager.navigateTo(stage, NavigationManager.DASHBOARD);
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private void showFeedback(String message, boolean isError) {
        feedbackLabel.setText(message);
        feedbackLabel.getStyleClass().removeAll("success-label", "error-label");
        feedbackLabel.getStyleClass().add(isError ? "error-label" : "success-label");
    }
}
