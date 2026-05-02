package com.inventory.controller;

import com.inventory.storage.ProductRepository;
import com.inventory.util.NavigationManager;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * DashboardController – displays summary statistics and navigation cards.
 */
public class DashboardController implements Initializable {

    @FXML private Label totalProductsLabel;
    @FXML private Label totalUnitsLabel;
    @FXML private Label inventoryValueLabel;
    @FXML private Label lowStockLabel;

    private final ProductRepository repo = ProductRepository.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        refreshStats();
    }

    /** Reloads aggregated statistics into the stat cards. */
    private void refreshStats() {
        totalProductsLabel.setText(String.valueOf(repo.getTotalProductCount()));
        totalUnitsLabel.setText(String.valueOf(repo.getTotalUnits()));
        inventoryValueLabel.setText(String.format("₹ %,.2f", repo.getTotalInventoryValue()));
        lowStockLabel.setText(String.valueOf(repo.getLowStockProducts().size()));
    }

    // ── Navigation handlers ──────────────────────────────────────────────────

    @FXML private void goAddProduct()    { navigate(NavigationManager.ADD_PRODUCT); }
    @FXML private void goViewProducts()  { navigate(NavigationManager.VIEW_PRODUCT); }
    @FXML private void goUpdateDelete()  { navigate(NavigationManager.UPDATE_DELETE); }
    @FXML private void goLowStock()      { navigate(NavigationManager.LOW_STOCK); }

    @FXML
    private void handleLogout() {
        navigate(NavigationManager.LOGIN);
    }

    private void navigate(String page) {
        Stage stage = (Stage) totalProductsLabel.getScene().getWindow();
        NavigationManager.navigateTo(stage, page);
    }
}
