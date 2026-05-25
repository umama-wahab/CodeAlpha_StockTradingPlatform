package com.stocktrading.ui;

import com.stocktrading.model.User;
import com.stocktrading.service.MarketSimulatorService;
import com.stocktrading.utils.ThemeManager;
import com.stocktrading.utils.FormatUtils;
import javafx.animation.FadeTransition;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Main application window.
 * Contains a sidebar for navigation and a content area that swaps panels.
 */
public class MainWindow {

    private final User                   user;
    private final MarketSimulatorService marketService;

    private Stage   stage;
    private StackPane contentArea;
    private Label   balanceLabel;

    // ── Sub-panels (lazy initialised) ─────────────────────────────────────────
    private DashboardPanel    dashboardPanel;
    private MarketPanel       marketPanel;
    private PortfolioPanel    portfolioPanel;
    private TransactionsPanel transactionsPanel;
    private WatchlistPanel    watchlistPanel;
    private AdminPanel        adminPanel;

    private Button activeNavBtn;

    public MainWindow(User user) {
        this.user          = user;
        this.marketService = new MarketSimulatorService();
        this.marketService.start();
    }

    public void show(Stage stage) {
        this.stage = stage;
        stage.setTitle("StockTrader Pro — " + user.getFullName());
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setResizable(true);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("main-root");

        // ── Top bar ───────────────────────────────────────────────────────────
        root.setTop(buildTopBar());

        // ── Sidebar ───────────────────────────────────────────────────────────
        root.setLeft(buildSidebar());

        // ── Content area ──────────────────────────────────────────────────────
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");
        root.setCenter(contentArea);

        // ── Init sub-panels ───────────────────────────────────────────────────
        dashboardPanel    = new DashboardPanel(user, marketService);
        marketPanel       = new MarketPanel(user, marketService);
        portfolioPanel    = new PortfolioPanel(user, marketService);
        transactionsPanel = new TransactionsPanel(user);
        watchlistPanel    = new WatchlistPanel(user, marketService);

        if (user.isAdmin()) {
            adminPanel = new AdminPanel();
        }

        // Show dashboard by default
        navigate(dashboardPanel.getRoot(), null);

        Scene scene = new Scene(root, 1280, 780);
        ThemeManager.register(scene);
        stage.setScene(scene);
        stage.show();

        // Fade in
        FadeTransition fade = new FadeTransition(Duration.millis(500), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    // ── Top bar ───────────────────────────────────────────────────────────────

    private HBox buildTopBar() {
        HBox bar = new HBox(16);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));

        Label appTitle = new Label("📈 StockTrader Pro");
        appTitle.getStyleClass().add("app-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Balance chip
        balanceLabel = new Label(FormatUtils.formatCurrency(user.getBalance()));
        balanceLabel.getStyleClass().add("balance-chip");

        // User chip
        Label userChip = new Label("👤 " + user.getUsername());
        userChip.getStyleClass().add("user-chip");

        // Theme toggle
        Button themeBtn = new Button("🌙");
        themeBtn.getStyleClass().add("icon-btn");
        themeBtn.setTooltip(new Tooltip("Toggle Dark/Light Theme"));
        themeBtn.setOnAction(e -> {
            ThemeManager.toggleTheme();
            themeBtn.setText(ThemeManager.isDark() ? "🌙" : "☀");
        });

        // Logout
        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("danger-btn-sm");
        logoutBtn.setOnAction(e -> doLogout());

        bar.getChildren().addAll(appTitle, spacer, balanceLabel, userChip, themeBtn, logoutBtn);
        return bar;
    }

    /** Called by sub-panels when user balance changes. */
    public void refreshBalance() {
        balanceLabel.setText(FormatUtils.formatCurrency(user.getBalance()));
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(24, 12, 24, 12));

        Label menuLabel = new Label("MENU");
        menuLabel.getStyleClass().add("sidebar-section-label");

        Button dashBtn   = navButton("🏠", "Dashboard");
        Button marketBtn = navButton("📊", "Market");
        Button portBtn   = navButton("💼", "Portfolio");
        Button txBtn     = navButton("📋", "Transactions");
        Button watchBtn  = navButton("⭐", "Watchlist");

        dashBtn.setOnAction(e   -> navigate(dashboardPanel.getRoot(), dashBtn));
        marketBtn.setOnAction(e -> navigate(marketPanel.getRoot(), marketBtn));
        portBtn.setOnAction(e   -> { portfolioPanel.refresh(); navigate(portfolioPanel.getRoot(), portBtn); });
        txBtn.setOnAction(e     -> { transactionsPanel.refresh(); navigate(transactionsPanel.getRoot(), txBtn); });
        watchBtn.setOnAction(e  -> navigate(watchlistPanel.getRoot(), watchBtn));

        sidebar.getChildren().addAll(menuLabel, dashBtn, marketBtn, portBtn, txBtn, watchBtn);

        if (user.isAdmin()) {
            Label adminLabel = new Label("ADMIN");
            adminLabel.getStyleClass().add("sidebar-section-label");
            Button adminBtn = navButton("⚙", "Admin Panel");
            adminBtn.setOnAction(e -> navigate(adminPanel.getRoot(), adminBtn));
            sidebar.getChildren().addAll(new Separator(), adminLabel, adminBtn);
        }

        // Mark dashboard as active initially
        dashBtn.getStyleClass().add("nav-btn-active");
        activeNavBtn = dashBtn;

        return sidebar;
    }

    private Button navButton(String icon, String label) {
        Button btn = new Button(icon + "  " + label);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    private void navigate(Node content, Button source) {
        if (activeNavBtn != null) activeNavBtn.getStyleClass().remove("nav-btn-active");
        if (source != null) {
            source.getStyleClass().add("nav-btn-active");
            activeNavBtn = source;
        }
        contentArea.getChildren().setAll(content);
        FadeTransition ft = new FadeTransition(Duration.millis(250), content);
        ft.setFromValue(0.3);
        ft.setToValue(1.0);
        ft.play();

        // Refresh balance on every navigation
        refreshBalance();
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    private void doLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Are you sure you want to logout?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                marketService.stop();
                ThemeManager.unregister(stage.getScene());
                LoginWindow login = new LoginWindow();
                login.show(stage);
            }
        });
    }
}
