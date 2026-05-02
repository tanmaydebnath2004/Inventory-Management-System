package com.inventory.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * NavigationManager – centralises all scene transitions.
 *
 * Every controller calls NavigationManager.navigateTo(stage, fxml) to switch
 * pages, keeping navigation logic out of individual controllers.
 */
public class NavigationManager {

    // Base path for FXML resources ───────────────────────────────────────────
    private static final String FXML_BASE = "/com/inventory/fxml/";
    private static final String CSS_PATH  = "/com/inventory/css/dark-theme.css";

    // FXML page constants ────────────────────────────────────────────────────
    public static final String LOGIN       = "Login.fxml";
    public static final String DASHBOARD   = "Dashboard.fxml";
    public static final String ADD_PRODUCT = "AddProduct.fxml";
    public static final String VIEW_PRODUCT= "ViewProducts.fxml";
    public static final String UPDATE_DELETE="UpdateDelete.fxml";
    public static final String LOW_STOCK   = "LowStock.fxml";

    // ── Navigation method ────────────────────────────────────────────────────

    /**
     * Loads an FXML page and sets it on the provided stage.
     *
     * @param stage    The JavaFX stage (window) to update.
     * @param fxmlFile One of the page constants defined above.
     */
    public static void navigateTo(Stage stage, String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    NavigationManager.class.getResource(FXML_BASE + fxmlFile));
            Parent root = loader.load();

            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root, 1100, 700);
            } else {
                scene.setRoot(root);
            }

            // Apply dark theme stylesheet
            String css = NavigationManager.class.getResource(CSS_PATH).toExternalForm();
            if (!scene.getStylesheets().contains(css)) {
                scene.getStylesheets().add(css);
            }

            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            System.err.println("[Nav] Failed to load " + fxmlFile + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Convenience overload – loads an FXML and returns the controller
     * so the caller can pass data to it before displaying.
     */
    public static <T> T loadWithController(Stage stage, String fxmlFile) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                NavigationManager.class.getResource(FXML_BASE + fxmlFile));
        Parent root = loader.load();

        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1100, 700);
        } else {
            scene.setRoot(root);
        }

        String css = NavigationManager.class.getResource(CSS_PATH).toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }

        stage.setScene(scene);
        stage.show();

        return loader.getController();
    }
}
