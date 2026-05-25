package com.stocktrading.ui;

import com.stocktrading.database.TransactionDAO;
import com.stocktrading.model.Transaction;
import com.stocktrading.model.User;
import com.stocktrading.service.ExportService;
import com.stocktrading.utils.FormatUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Displays a user's full transaction history with export options.
 */
public class TransactionsPanel {

    private final User           user;
    private final TransactionDAO txDAO         = new TransactionDAO();
    private final ExportService  exportService = new ExportService();

    private final BorderPane     root          = new BorderPane();
    private final ObservableList<Transaction> txList = FXCollections.observableArrayList();

    private Label totalBuysLbl;
    private Label totalSellsLbl;
    private Label totalPLLbl;

    public TransactionsPanel(User user) {
        this.user = user;
        buildUI();
        refresh();
    }

    public Node getRoot() { return root; }

    public void refresh() {
        List<Transaction> fresh = txDAO.findByUser(user.getId());
        javafx.application.Platform.runLater(() -> {
            txList.setAll(fresh);
            updateSummary();
        });
    }

    // ── Build ─────────────────────────────────────────────────────────────────

    private void buildUI() {
        root.getStyleClass().add("panel-root");

        VBox content = new VBox(20);
        content.setPadding(new Insets(28));

        Label title = new Label("📋 Transaction History");
        title.getStyleClass().add("panel-title");

        // ── Summary chips ─────────────────────────────────────────────────────
        HBox summaryRow = new HBox(16);
        totalBuysLbl  = new Label("0");
        totalSellsLbl = new Label("0");
        totalPLLbl    = new Label("$0.00");
        summaryRow.getChildren().addAll(
                chip("Total Buys",  totalBuysLbl),
                chip("Total Sells", totalSellsLbl),
                chip("Realised P&L",totalPLLbl)
        );

        // ── Toolbar ───────────────────────────────────────────────────────────
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        // Filter by type
        ComboBox<String> typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll("All", "BUY", "SELL");
        typeFilter.setValue("All");
        typeFilter.setOnAction(e -> applyFilter(typeFilter.getValue()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn    = new Button("🔄 Refresh");
        refreshBtn.getStyleClass().add("secondary-btn");
        refreshBtn.setOnAction(e -> refresh());

        Button exportCsvBtn  = new Button("📥 Export CSV");
        exportCsvBtn.getStyleClass().add("secondary-btn");
        exportCsvBtn.setOnAction(e -> exportCSV());

        toolbar.getChildren().addAll(new Label("Filter: "), typeFilter, spacer, refreshBtn, exportCsvBtn);

        // ── Table ─────────────────────────────────────────────────────────────
        TableView<Transaction> table = new TableView<>(txList);
        table.getStyleClass().add("market-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPlaceholder(new Label("No transactions found."));

        TableColumn<Transaction,String> dateCol = new TableColumn<>("Date / Time");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFormattedDate()));
        dateCol.setPrefWidth(155);

        TableColumn<Transaction,String> symCol = new TableColumn<>("Symbol");
        symCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStockSymbol()));
        symCol.setPrefWidth(85);

        TableColumn<Transaction,String> nameCol = new TableColumn<>("Company");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCompanyName()));
        nameCol.setPrefWidth(180);

        TableColumn<Transaction,String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTypeLabel()));
        typeCol.setPrefWidth(80);
        typeCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("BUY".equals(item)
                        ? "-fx-text-fill:#00C853; -fx-font-weight:bold;"
                        : "-fx-text-fill:#FF3B30; -fx-font-weight:bold;");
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

        TableColumn<Transaction,String> plCol = new TableColumn<>("P&L");
        plCol.setCellValueFactory(c -> {
            double pl = c.getValue().getProfitLoss();
            return new SimpleStringProperty(pl != 0 ? FormatUtils.formatProfitLoss(pl) : "—");
        });
        plCol.setPrefWidth(110);
        plCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || "—".equals(item)) { setText(empty ? null : "—"); setStyle(""); return; }
                setText(item);
                setStyle(item.startsWith("+")
                        ? "-fx-text-fill:#00C853; -fx-font-weight:bold;"
                        : "-fx-text-fill:#FF3B30; -fx-font-weight:bold;");
            }
        });

        table.getColumns().addAll(dateCol, symCol, nameCol, typeCol, qtyCol, priceCol, totalCol, plCol);

        content.getChildren().addAll(title, summaryRow, toolbar, table);
        root.setCenter(content);
    }

    // ── Filter ────────────────────────────────────────────────────────────────

    private void applyFilter(String type) {
        if ("All".equals(type)) {
            // show all
            refresh();
        } else {
            List<Transaction> all = txDAO.findByUser(user.getId());
            txList.setAll(all.stream()
                    .filter(t -> type.equals(t.getTypeLabel()))
                    .toList());
        }
    }

    // ── Summary ───────────────────────────────────────────────────────────────

    private void updateSummary() {
        long buys  = txList.stream().filter(Transaction::isBuy).count();
        long sells = txList.stream().filter(Transaction::isSell).count();
        double pl  = txList.stream().filter(Transaction::isSell)
                           .mapToDouble(Transaction::getProfitLoss).sum();

        totalBuysLbl.setText(String.valueOf(buys));
        totalSellsLbl.setText(String.valueOf(sells));
        totalPLLbl.setText(FormatUtils.formatProfitLoss(pl));
        totalPLLbl.setStyle(pl >= 0 ? "-fx-text-fill:#00C853;" : "-fx-text-fill:#FF3B30;");
    }

    // ── Export ────────────────────────────────────────────────────────────────

    private void exportCSV() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Transactions");
        chooser.setInitialFileName("transactions_" + user.getUsername() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = chooser.showSaveDialog(root.getScene().getWindow());
        if (file != null) {
            boolean ok = exportService.exportTransactionsCSV(user, txList, file);
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText(null);
            a.setContentText(ok ? "Exported to: " + file.getName() : "Export failed.");
            a.showAndWait();
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private VBox chip(String label, Label valueLabel) {
        VBox box = new VBox(4);
        box.getStyleClass().add("summary-chip");
        box.setPadding(new Insets(14, 20, 14, 20));
        Label lbl = new Label(label);
        lbl.getStyleClass().add("chip-title");
        valueLabel.getStyleClass().add("chip-value");
        box.getChildren().addAll(lbl, valueLabel);
        return box;
    }
}
