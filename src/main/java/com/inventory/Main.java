package com.inventory;

import com.inventory.storage.DatabaseConnection;
import com.inventory.util.NavigationManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main – JavaFX application entry point.
 *
 * Startup sequence:
 *   1. Initialise MySQL connection pool (fails gracefully → file fallback).
 *   2. Show the Login page.
 *   3. On exit, shut down the pool cleanly.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Inventory Management System");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setResizable(true);

        // ── Initialise MySQL pool ────────────────────────────────────────────
        // This is non-blocking for the UI: if MySQL is down the app still
        // works via file storage. The Login page shows the active backend.
        DatabaseConnection.initialize();

        // ── Graceful pool shutdown on window close ───────────────────────────
        primaryStage.setOnCloseRequest(e -> DatabaseConnection.shutdown());

        NavigationManager.navigateTo(primaryStage, NavigationManager.LOGIN);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
