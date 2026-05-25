package com.stocktrading;

import com.stocktrading.database.DatabaseManager;
import com.stocktrading.service.MarketSimulatorService;
import com.stocktrading.ui.LoginWindow;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Main application entry point for Stock Trading Platform.
 * Initialises the database connection, market simulator, and launches the GUI.
 */
public class Main extends Application {

    private MarketSimulatorService marketSimulator;

    @Override
    public void start(Stage primaryStage) {
        // Test DB connectivity early
        if (!DatabaseManager.getInstance().testConnection()) {
            showDbErrorAlert();
            return;
        }

        // Launch the login window
        LoginWindow loginWindow = new LoginWindow();
        loginWindow.show(primaryStage);
    }

    @Override
    public void stop() {
        // Graceful shutdown
        if (marketSimulator != null) {
            marketSimulator.stop();
        }
        DatabaseManager.getInstance().closeConnection();
        Platform.exit();
    }

    private void showDbErrorAlert() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Database Error");
        alert.setHeaderText("Cannot connect to MySQL database");
        alert.setContentText(
                "Please ensure MySQL is running and the database 'stock_trading_db' exists.\n" +
                "Check DatabaseConfig.java for connection settings.");
        alert.showAndWait();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
