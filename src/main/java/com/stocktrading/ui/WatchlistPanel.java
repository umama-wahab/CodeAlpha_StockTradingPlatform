package com.stocktrading.ui;

import com.stocktrading.database.DatabaseManager;
import com.stocktrading.model.Stock;
import com.stocktrading.model.User;
import com.stocktrading.service.MarketSimulatorService;
import com.stocktrading.utils.FormatUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.*;

/**
 * Watchlist panel — users can pin stocks for quick monitoring.
 */
public class WatchlistPanel {

    private static final Logger LOGGER = Logger.getLogger(WatchlistPanel.class.getName());

    private final User                   user;
    private final MarketSimulatorService marketService;
    private final BorderPane             root    = new BorderPane();
    private final ObservableList<Stock>  watched = FXCollections.observableArrayList();

    public WatchlistPanel(User user, MarketSimulatorService marketService) {
        this.user          = user;
        this.marketService = marketService;
        buildUI();
        loadWatchlist();
    }

    public Node getRoot() { return root; }

    // ── Build ─────────────────────────────────────────────────────────────────

    private void buildUI() {
        root.getStyleClass().add("panel-root");

        VBox content = new VBox(20);
        content.setPadding(new Insets(28));

        Label title = new Label("⭐ Watchlist");
        title.getStyleClass().add("panel-title");
        Label sub = new Label("Monitor your favourite stocks in real time.");
        sub.getStyleClass().add("panel-subtitle");

        // ── Add stock row ─────────────────────────────────────────────────────
        HBox addRow = new HBox(12);
        addRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<Stock> picker = new ComboBox<>();
        picker.setItems(marketService.getStockList());
        picker.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Stock s)  { return s == null ? "" : s.getSymbol() + " — " + s.getCompanyName(); }
            @Override public Stock fromString(String s){ return null; }
        });
        picker.setPromptText("Select a stock…");
        picker.setPrefWidth(320);

        Button addBtn = new Button("➕ Add to Watchlist");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setOnAction(e -> {
            Stock s = picker.getValue();
            if (s != null) { addToWatchlist(s); picker.setValue(null); }
        });

        addRow.getChildren().addAll(picker, addBtn);

        // ── Table ─────────────────────────────────────────────────────────────
        TableView<Stock> table = new TableView<>(watched);
        table.getStyleClass().add("market-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPlaceholder(new Label("Your watchlist is empty. Add stocks above."));

        TableColumn<Stock,String> symCol = new TableColumn<>("Symbol");
        symCol.setCellValueFactory(c -> c.getValue().symbolProperty());
        symCol.setPrefWidth(90);

        TableColumn<Stock,String> nameCol = new TableColumn<>("Company");
        nameCol.setCellValueFactory(c -> c.getValue().companyNameProperty());
        nameCol.setPrefWidth(200);

        TableColumn<Stock,String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getCurrentPrice())));
        priceCol.setPrefWidth(110);

        TableColumn<Stock,String> chgCol = new TableColumn<>("Change %");
        chgCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatPercent(c.getValue().getDailyChange())));
        chgCol.setPrefWidth(110);
        chgCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                boolean gain = !item.startsWith("-");
                setStyle(gain ? "-fx-text-fill:#00C853;-fx-font-weight:bold;"
                              : "-fx-text-fill:#FF3B30;-fx-font-weight:bold;");
            }
        });

        TableColumn<Stock,String> highCol = new TableColumn<>("High");
        highCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getHighPrice())));
        highCol.setPrefWidth(100);

        TableColumn<Stock,String> lowCol = new TableColumn<>("Low");
        lowCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getLowPrice())));
        lowCol.setPrefWidth(100);

        TableColumn<Stock,String> volCol = new TableColumn<>("Volume");
        volCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatVolume(c.getValue().getVolume())));
        volCol.setPrefWidth(100);

        TableColumn<Stock,Void> removeCol = new TableColumn<>("Remove");
        removeCol.setPrefWidth(90);
        removeCol.setCellFactory(tc -> new TableCell<>() {
            private final Button btn = new Button("✕");
            { btn.getStyleClass().add("danger-btn-sm");
              btn.setOnAction(e -> removeFromWatchlist(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(symCol, nameCol, priceCol, chgCol, highCol, lowCol, volCol, removeCol);

        content.getChildren().addAll(title, sub, addRow, table);
        root.setCenter(content);
    }

    // ── DB operations ─────────────────────────────────────────────────────────

    private void loadWatchlist() {
        String sql = "SELECT s.* FROM watchlist w JOIN stocks s ON w.stock_id = s.id " +
                     "WHERE w.user_id = ? ORDER BY s.symbol";
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();
            List<Integer> ids = new ArrayList<>();
            while (rs.next()) ids.add(rs.getInt("id"));
            // Map IDs to live Stock objects
            List<Stock> live = marketService.getStockList().stream()
                    .filter(s -> ids.contains(s.getId())).toList();
            watched.setAll(live);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "loadWatchlist failed.", e);
        }
    }

    private void addToWatchlist(Stock s) {
        if (watched.stream().anyMatch(w -> w.getId() == s.getId())) return;
        String sql = "INSERT IGNORE INTO watchlist (user_id, stock_id) VALUES (?, ?)";
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, user.getId());
            ps.setInt(2, s.getId());
            ps.executeUpdate();
            watched.add(s);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "addToWatchlist failed.", e);
        }
    }

    private void removeFromWatchlist(Stock s) {
        String sql = "DELETE FROM watchlist WHERE user_id = ? AND stock_id = ?";
        try (PreparedStatement ps = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, user.getId());
            ps.setInt(2, s.getId());
            ps.executeUpdate();
            watched.remove(s);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "removeFromWatchlist failed.", e);
        }
    }
}
