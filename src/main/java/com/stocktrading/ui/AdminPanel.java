package com.stocktrading.ui;

import com.stocktrading.database.TransactionDAO;
import com.stocktrading.database.UserDAO;
import com.stocktrading.model.Transaction;
import com.stocktrading.model.User;
import com.stocktrading.utils.FormatUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Admin panel — view all users and all transactions across the platform.
 * Only visible to users with Role == ADMIN.
 */
public class AdminPanel {

    private final UserDAO        userDAO = new UserDAO();
    private final TransactionDAO txDAO   = new TransactionDAO();

    private final BorderPane root = new BorderPane();

    public AdminPanel() { buildUI(); }

    public Node getRoot() { return root; }

    // ── Build ─────────────────────────────────────────────────────────────────

    private void buildUI() {
        root.getStyleClass().add("panel-root");

        VBox content = new VBox(24);
        content.setPadding(new Insets(28));

        Label title = new Label("⚙ Admin Panel");
        title.getStyleClass().add("panel-title");
        Label sub = new Label("Platform-wide user and transaction management.");
        sub.getStyleClass().add("panel-subtitle");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("👥 Users",        buildUsersTab()),
                new Tab("📋 All Trades",   buildAllTradesTab())
        );
        VBox.setVgrow(tabs, Priority.ALWAYS);

        content.getChildren().addAll(title, sub, tabs);
        root.setCenter(content);
    }

    // ── Users tab ─────────────────────────────────────────────────────────────

    private Node buildUsersTab() {
        List<User> users = userDAO.findAll();
        ObservableList<User> list = FXCollections.observableArrayList(users);

        TableView<User> table = new TableView<>(list);
        table.getStyleClass().add("market-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<User,String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        idCol.setPrefWidth(60);

        TableColumn<User,String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        nameCol.setPrefWidth(160);

        TableColumn<User,String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        userCol.setPrefWidth(120);

        TableColumn<User,String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        emailCol.setPrefWidth(200);

        TableColumn<User,String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().name()));
        roleCol.setPrefWidth(80);

        TableColumn<User,String> balCol = new TableColumn<>("Balance");
        balCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatCurrency(c.getValue().getBalance())));
        balCol.setPrefWidth(130);

        TableColumn<User,String> createdCol = new TableColumn<>("Joined");
        createdCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().toLocalDate().toString() : ""));
        createdCol.setPrefWidth(110);

        table.getColumns().addAll(idCol, nameCol, userCol, emailCol, roleCol, balCol, createdCol);

        VBox box = new VBox(12);
        box.setPadding(new Insets(16));
        Label count = new Label("Total users: " + users.size());
        count.getStyleClass().add("hint-label");
        box.getChildren().addAll(count, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    // ── All trades tab ────────────────────────────────────────────────────────

    private Node buildAllTradesTab() {
        List<Transaction> txs = txDAO.findAll(500);
        ObservableList<Transaction> list = FXCollections.observableArrayList(txs);

        TableView<Transaction> table = new TableView<>(list);
        table.getStyleClass().add("market-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Transaction,String> dateCol = new TableColumn<>("Date/Time");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFormattedDate()));
        dateCol.setPrefWidth(155);

        TableColumn<Transaction,String> userCol = new TableColumn<>("User ID");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getUserId())));
        userCol.setPrefWidth(80);

        TableColumn<Transaction,String> symCol = new TableColumn<>("Symbol");
        symCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStockSymbol()));
        symCol.setPrefWidth(90);

        TableColumn<Transaction,String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTypeLabel()));
        typeCol.setPrefWidth(80);
        typeCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("BUY".equals(item)
                        ? "-fx-text-fill:#00C853;-fx-font-weight:bold;"
                        : "-fx-text-fill:#FF3B30;-fx-font-weight:bold;");
            }
        });

        TableColumn<Transaction,String> qtyCol = new TableColumn<>("Qty");
        qtyCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantity())));
        qtyCol.setPrefWidth(70);

        TableColumn<Transaction,String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getPrice())));
        priceCol.setPrefWidth(100);

        TableColumn<Transaction,String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(c -> new SimpleStringProperty(FormatUtils.formatCurrency(c.getValue().getTotalAmount())));
        totalCol.setPrefWidth(120);

        table.getColumns().addAll(dateCol, userCol, symCol, typeCol, qtyCol, priceCol, totalCol);

        VBox box = new VBox(12);
        box.setPadding(new Insets(16));
        Label count = new Label("Showing last 500 transactions");
        count.getStyleClass().add("hint-label");
        box.getChildren().addAll(count, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }
}
