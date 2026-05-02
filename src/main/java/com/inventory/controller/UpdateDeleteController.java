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
 * UpdateDeleteController – search for a product by ID then update or delete it.
 */
public class UpdateDeleteController {

    // ── Search section ───────────────────────────────────────────────────────
    @FXML private TextField searchIdField;
    @FXML private Label     searchFeedback;

    // ── Edit form ────────────────────────────────────────────────────────────
    @FXML private TextField        editIdField;       // read-only
    @FXML private TextField        editNameField;
    @FXML private ComboBox<String> editCategoryCombo;
    @FXML private TextField        editQuantityField;
    @FXML private TextField        editPriceField;
    @FXML private Label            formFeedback;

    // ── Edit form container (hidden until a product is loaded) ───────────────
    @FXML private javafx.scene.layout.VBox editFormBox;

    private final ProductRepository repo = ProductRepository.getInstance();
    private Product currentProduct;   // product currently loaded in the form

    @FXML
    public void initialize() {
        editCategoryCombo.getItems().addAll(
            "Electronics", "Clothing", "Food & Beverages",
            "Furniture", "Books", "Stationery", "Health & Beauty",
            "Sports", "Toys", "Other"
        );
        editFormBox.setVisible(false);
        editFormBox.setManaged(false);
    }

    // ── Search ───────────────────────────────────────────────────────────────

    @FXML
    private void handleSearch() {
        String id = searchIdField.getText().trim();
        if (id.isEmpty()) {
            setSearchFeedback("Enter a Product ID to search.", true);
            return;
        }

        repo.findById(id).ifPresentOrElse(product -> {
            currentProduct = product;
            populateForm(product);
            editFormBox.setVisible(true);
            editFormBox.setManaged(true);
            setSearchFeedback("Product found: " + product.getName(), false);
        }, () -> {
            setSearchFeedback("No product found with ID: " + id, true);
            hideForm();
        });
    }

    // ── Update ───────────────────────────────────────────────────────────────

    @FXML
    private void handleUpdate() {
        if (currentProduct == null) return;

        String name     = editNameField.getText().trim();
        String category = editCategoryCombo.getValue();
        String qtyStr   = editQuantityField.getText().trim();
        String priceStr = editPriceField.getText().trim();

        String error = ValidationUtil.validateAll(currentProduct.getId(), name, category, qtyStr, priceStr);
        if (error != null) {
            setFormFeedback(error, true);
            return;
        }

        currentProduct.setName(name);
        currentProduct.setCategory(category);
        currentProduct.setQuantity(Integer.parseInt(qtyStr));
        currentProduct.setPrice(Double.parseDouble(priceStr));

        repo.updateProduct(currentProduct);
        setFormFeedback("✔  Product updated successfully!", false);
    }

    // ── Delete ───────────────────────────────────────────────────────────────

    @FXML
    private void handleDelete() {
        if (currentProduct == null) return;

        boolean confirmed = AlertUtil.confirm("Confirm Delete",
                "Delete '" + currentProduct.getName() + "' (ID: " + currentProduct.getId() + ")?\n\nThis cannot be undone.");
        if (!confirmed) return;

        repo.deleteProduct(currentProduct.getId());
        AlertUtil.info("Deleted", "Product '" + currentProduct.getName() + "' has been removed.");
        currentProduct = null;
        searchIdField.clear();
        hideForm();
        setSearchFeedback("Product deleted.", false);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void populateForm(Product p) {
        editIdField.setText(p.getId());
        editNameField.setText(p.getName());
        editCategoryCombo.setValue(p.getCategory());
        editQuantityField.setText(String.valueOf(p.getQuantity()));
        editPriceField.setText(String.valueOf(p.getPrice()));
        formFeedback.setText("");
    }

    private void hideForm() {
        editFormBox.setVisible(false);
        editFormBox.setManaged(false);
    }

    private void setSearchFeedback(String msg, boolean error) {
        searchFeedback.setText(msg);
        searchFeedback.getStyleClass().removeAll("success-label", "error-label");
        searchFeedback.getStyleClass().add(error ? "error-label" : "success-label");
    }

    private void setFormFeedback(String msg, boolean error) {
        formFeedback.setText(msg);
        formFeedback.getStyleClass().removeAll("success-label", "error-label");
        formFeedback.getStyleClass().add(error ? "error-label" : "success-label");
    }

    @FXML
    private void goBack() {
        Stage stage = (Stage) searchIdField.getScene().getWindow();
        NavigationManager.navigateTo(stage, NavigationManager.DASHBOARD);
    }
}
