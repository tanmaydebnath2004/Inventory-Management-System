package com.inventory.controller;

import com.inventory.model.Product;
import com.inventory.storage.ProductRepository;
import com.inventory.util.NavigationManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * ViewProductsController – shows all products in a sortable TableView
 * with live search and row highlighting for low stock.
 */
public class ViewProductsController implements Initializable {

    // ── Table columns ────────────────────────────────────────────────────────
    @FXML private TableView<Product>          productTable;
    @FXML private TableColumn<Product,String> colId;
    @FXML private TableColumn<Product,String> colName;
    @FXML private TableColumn<Product,String> colCategory;
    @FXML private TableColumn<Product,Integer>colQuantity;
    @FXML private TableColumn<Product,Double> colPrice;
    @FXML private TableColumn<Product,Double> colTotal;

    @FXML private TextField searchField;
    @FXML private Label     countLabel;

    private final ProductRepository    repo = ProductRepository.getInstance();
    private final ObservableList<Product> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Bind columns to Product properties
        colId      .setCellValueFactory(new PropertyValueFactory<>("id"));
        colName    .setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colPrice   .setCellValueFactory(new PropertyValueFactory<>("price"));
        colTotal   .setCellValueFactory(new PropertyValueFactory<>("totalValue"));

        // Format price & total as currency
        colPrice.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("₹ %,.2f", v));
            }
        });
        colTotal.setCellFactory(col -> new TableCell<>() {
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("₹ %,.2f", v));
            }
        });

        // Row factory – highlight low-stock rows
        productTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                getStyleClass().removeAll("low-stock-row");
                if (!empty && p != null && p.isLowStock()) {
                    getStyleClass().add("low-stock-row");
                }
            }
        });

        productTable.setItems(data);
        productTable.setPlaceholder(new Label("No products found."));

        loadAll();

        // Live search on keystroke
        searchField.textProperty().addListener((obs, o, n) -> performSearch(n));
    }

    // ── Data loading ─────────────────────────────────────────────────────────

    private void loadAll() {
        applyList(repo.getAllProducts());
    }

    private void performSearch(String query) {
        applyList(repo.search(query));
    }

    private void applyList(List<Product> list) {
        data.setAll(list);
        countLabel.setText("Showing " + list.size() + " product(s)");
    }

    // ── Sorting shortcuts ────────────────────────────────────────────────────

    @FXML
    private void sortByPrice() {
        productTable.getSortOrder().clear();
        colPrice.setSortType(TableColumn.SortType.ASCENDING);
        productTable.getSortOrder().add(colPrice);
        productTable.sort();
    }

    @FXML
    private void sortByQuantity() {
        productTable.getSortOrder().clear();
        colQuantity.setSortType(TableColumn.SortType.ASCENDING);
        productTable.getSortOrder().add(colQuantity);
        productTable.sort();
    }

    @FXML
    private void handleRefresh() {
        searchField.clear();
        loadAll();
    }

    @FXML
    private void goBack() {
        Stage stage = (Stage) productTable.getScene().getWindow();
        NavigationManager.navigateTo(stage, NavigationManager.DASHBOARD);
    }
}
