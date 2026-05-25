package com.stocktrading.ui;

import com.stocktrading.service.AuthenticationService;
import com.stocktrading.model.User;
import com.stocktrading.utils.ThemeManager;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Optional;

/**
 * Login and Registration window.
 * Uses a card-based layout with tab switching between Login / Register panels.
 */
public class LoginWindow {

    private final AuthenticationService authService = new AuthenticationService();
    private Stage stage;
    private Label  statusLabel;

    public void show(Stage stage) {
        this.stage = stage;
        stage.setTitle("Stock Trading Platform — Login");
        stage.setMinWidth(480);
        stage.setMinHeight(600);
        stage.setResizable(false);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("login-root");

        // ── Left brand panel ──────────────────────────────────────────────────
        VBox brandPanel = buildBrandPanel();
        root.setLeft(brandPanel);

        // ── Right auth panel ──────────────────────────────────────────────────
        VBox authPanel = buildAuthPanel();
        root.setCenter(authPanel);

        Scene scene = new Scene(root, 900, 600);
        ThemeManager.register(scene);
        stage.setScene(scene);
        stage.show();

        // Fade in
        FadeTransition fade = new FadeTransition(Duration.millis(600), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    // ── Brand panel (left half) ───────────────────────────────────────────────

    private VBox buildBrandPanel() {
        VBox panel = new VBox(16);
        panel.getStyleClass().add("brand-panel");
        panel.setPrefWidth(380);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(48));

        Label logo = new Label("📈");
        logo.setStyle("-fx-font-size:64px;");

        Label title = new Label("StockTrader Pro");
        title.getStyleClass().add("brand-title");

        Label subtitle = new Label("Professional Trading Simulation");
        subtitle.getStyleClass().add("brand-subtitle");

        Separator sep = new Separator();
        sep.setMaxWidth(200);

        Label[] features = {
            new Label("🔴  Real-time Market Simulation"),
            new Label("📊  Portfolio Analytics"),
            new Label("💼  Transaction History"),
            new Label("🌙  Dark & Light Themes"),
        };
        VBox featureBox = new VBox(10);
        featureBox.setAlignment(Pos.CENTER_LEFT);
        for (Label f : features) {
            f.getStyleClass().add("feature-item");
            featureBox.getChildren().add(f);
        }

        panel.getChildren().addAll(logo, title, subtitle, sep, featureBox);
        return panel;
    }

    // ── Auth panel (right half) ───────────────────────────────────────────────

    private VBox buildAuthPanel() {
        VBox panel = new VBox(0);
        panel.getStyleClass().add("auth-panel");
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(48, 64, 48, 64));

        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("auth-tabs");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab loginTab    = new Tab("Sign In",   buildLoginForm());
        Tab registerTab = new Tab("Register",  buildRegisterForm());
        tabPane.getTabs().addAll(loginTab, registerTab);

        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(340);

        panel.getChildren().addAll(tabPane, statusLabel);
        return panel;
    }

    // ── Login form ────────────────────────────────────────────────────────────

    private VBox buildLoginForm() {
        VBox form = new VBox(14);
        form.setPadding(new Insets(32, 0, 16, 0));
        form.setAlignment(Pos.TOP_CENTER);

        Label heading = new Label("Welcome back");
        heading.getStyleClass().add("form-heading");

        TextField     userField = styledField("Username", false);
        PasswordField passField = (PasswordField) styledField("Password", true);

        Button loginBtn = new Button("Sign In");
        loginBtn.getStyleClass().add("primary-btn");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> doLogin(userField.getText(), passField.getText()));

        // Allow Enter key
        passField.setOnAction(e -> doLogin(userField.getText(), passField.getText()));

        Label demo = new Label("Demo: username=john_doe  password=demo1234");
        demo.getStyleClass().add("hint-label");

        form.getChildren().addAll(heading, userField, passField, loginBtn, demo);
        return form;
    }

    // ── Register form ─────────────────────────────────────────────────────────

    private VBox buildRegisterForm() {
        VBox form = new VBox(14);
        form.setPadding(new Insets(32, 0, 16, 0));
        form.setAlignment(Pos.TOP_CENTER);

        Label heading = new Label("Create an account");
        heading.getStyleClass().add("form-heading");

        TextField     nameField   = styledField("Full Name", false);
        TextField     emailField  = styledField("Email Address", false);
        TextField     userField   = styledField("Username", false);
        PasswordField passField   = (PasswordField) styledField("Password (min 6 chars)", true);
        PasswordField confirmPass = (PasswordField) styledField("Confirm Password", true);

        Button regBtn = new Button("Create Account");
        regBtn.getStyleClass().add("primary-btn");
        regBtn.setMaxWidth(Double.MAX_VALUE);
        regBtn.setOnAction(e -> doRegister(
                nameField.getText(), emailField.getText(),
                userField.getText(), passField.getText(), confirmPass.getText()));

        Label note = new Label("New accounts start with $100,000 virtual balance.");
        note.getStyleClass().add("hint-label");

        form.getChildren().addAll(heading, nameField, emailField, userField,
                passField, confirmPass, regBtn, note);
        return form;
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void doLogin(String username, String password) {
        clearStatus();
        if (username.isBlank() || password.isBlank()) {
            showError("Please enter your username and password.");
            return;
        }
        Optional<User> opt = authService.login(username.trim(), password);
        if (opt.isPresent()) {
            showSuccess("Login successful! Loading dashboard...");
            Platform.runLater(() -> {
                MainWindow mainWindow = new MainWindow(opt.get());
                mainWindow.show(stage);
            });
        } else {
            showError("Invalid username or password.");
        }
    }

    private void doRegister(String fullName, String email, String username,
                            String password, String confirm) {
        clearStatus();
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }
        String error = authService.getRegistrationError(username, email, fullName, password);
        if (error != null) {
            showError(error);
            return;
        }
        Optional<User> opt = authService.register(username, email, fullName, password);
        if (opt.isPresent()) {
            showSuccess("Account created! You can now sign in.");
        } else {
            showError("Registration failed. Please try again.");
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private TextField styledField(String prompt, boolean isPassword) {
        TextField field = isPassword ? new PasswordField() : new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("auth-field");
        field.setMaxWidth(Double.MAX_VALUE);
        return field;
    }

    private void showError(String msg) {
        statusLabel.setText("⚠  " + msg);
        statusLabel.getStyleClass().removeAll("success-text");
        statusLabel.getStyleClass().add("error-text");
    }

    private void showSuccess(String msg) {
        statusLabel.setText("✓  " + msg);
        statusLabel.getStyleClass().removeAll("error-text");
        statusLabel.getStyleClass().add("success-text");
    }

    private void clearStatus() {
        statusLabel.setText("");
    }
}
