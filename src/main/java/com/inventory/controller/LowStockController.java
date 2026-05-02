package com.inventory.controller;

import com.inventory.model.Product;
import com.inventory.storage.ProductRepository;
import com.inventory.util.NavigationManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * LowStockController – displays only products with quantity below threshold.
 */
public class LowStockController implements Initializable {

    @FXML private TableView<Product>           table;
    @FXML private TableColumn<Product,String>  colId;
    @FXML private TableColumn<Product,String>  colName;
    @FXML private TableColumn<Product,String>  colCategory;
    @FXML private TableColumn<Product,Integer> colQuantity;
    @FXML private TableColumn<Product,Double>  colPrice;
    @FXML private Label                        summaryLabel;

    private final ProductRepository repo = ProductRepository.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId      .setCellValueFactory(new PropertyValueFactory<>("id"));
        colName    .setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colPrice   .setCellValueFactory(new PropertyValueFactory<>("price"));

        // Highlight quantity cell in red when very low (< 5)
        colQuantity.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.valueOf(v));
                    setStyle(v < 5
                        ? "-fx-text-fill: #ff4d4d; -fx-font-weight: bold;"
                        : "-fx-text-fill: #ffcc44; -fx-font-weight: bold;");
                }
            }
        });

        table.setPlaceholder(new Label("🎉  All products are adequately stocked!"));

        loadLowStock();
    }

    private void loadLowStock() {
        List<Product> low = repo.getLowStockProducts();
        table.setItems(FXCollections.observableArrayList(low));
        summaryLabel.setText(low.isEmpty()
            ? "All stock levels are healthy."
            : "⚠  " + low.size() + " product(s) are running low on stock (quantity < 10).");
    }

    @FXML
    private void handleRefresh() {
        loadLowStock();
    }

    @FXML
    private void goBack() {
        Stage stage = (Stage) table.getScene().getWindow();
        NavigationManager.navigateTo(stage, NavigationManager.DASHBOARD);
    }
}
