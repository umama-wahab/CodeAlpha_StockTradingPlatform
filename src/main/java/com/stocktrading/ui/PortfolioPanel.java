package com.stocktrading.ui;

import com.stocktrading.database.PortfolioDAO;
import com.stocktrading.model.PortfolioHolding;
import com.stocktrading.model.Stock;
import com.stocktrading.model.User;
import com.stocktrading.service.ExportService;
import com.stocktrading.service.MarketSimulatorService;
import com.stocktrading.service.TradingService;
import com.stocktrading.utils.FormatUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Portfolio panel showing user holdings and unrealised P&L.
 */
public class PortfolioPanel {

    private final User user;
    private final MarketSimulatorService marketService;

    private final PortfolioDAO portfolioDAO = new PortfolioDAO();
    private final TradingService tradingService = new TradingService();
    private final ExportService exportService = new ExportService();

    private final BorderPane root = new BorderPane();

    private final ObservableList<PortfolioHolding> holdings =
            FXCollections.observableArrayList();

    // Summary labels
    private Label totalValueLbl;
    private Label totalInvestedLbl;
    private Label totalPLLbl;

    public PortfolioPanel(User user, MarketSimulatorService marketService) {
        this.user = user;
        this.marketService = marketService;

        buildUI();
        refresh();
    }

    public Node getRoot() {
        return root;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Refresh Portfolio
    // ─────────────────────────────────────────────────────────────────────────

    public void refresh() {

        List<PortfolioHolding> fresh =
                portfolioDAO.findByUser(user.getId());

        // Update live prices
        for (PortfolioHolding h : fresh) {

            marketService.getStockList().stream()
                    .filter(s -> s.getId() == h.getStockId())
                    .findFirst()
                    .ifPresent(s -> h.setCurrentPrice(s.getCurrentPrice()));
        }

        javafx.application.Platform.runLater(() -> {
            holdings.setAll(fresh);
            updateSummary();
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Build UI
    // ─────────────────────────────────────────────────────────────────────────

    private void buildUI() {

        root.getStyleClass().add("panel-root");

        VBox content = new VBox(20);
        content.setPadding(new Insets(28));

        Label title = new Label("💼 My Portfolio");
        title.getStyleClass().add("panel-title");

        // Toolbar
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_RIGHT);

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.getStyleClass().add("secondary-btn");
        refreshBtn.setOnAction(e -> refresh());

        Button exportCsvBtn = new Button("📥 Export CSV");
        exportCsvBtn.getStyleClass().add("secondary-btn");
        exportCsvBtn.setOnAction(e -> exportCSV());

        Button exportTxtBtn = new Button("📄 Export TXT");
        exportTxtBtn.getStyleClass().add("secondary-btn");
        exportTxtBtn.setOnAction(e -> exportTXT());

        toolbar.getChildren().addAll(
                refreshBtn,
                exportCsvBtn,
                exportTxtBtn
        );

        // Portfolio Table
        TableView<PortfolioHolding> table =
                new TableView<>(holdings);

        table.getStyleClass().add("market-table");

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        table.setPlaceholder(
                new Label("No holdings. Buy stocks from the Market tab.")
        );

        // Columns

        TableColumn<PortfolioHolding, String> symCol =
                col("Symbol", 90);

        symCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getStockSymbol()
                )
        );

        TableColumn<PortfolioHolding, String> nameCol =
                col("Company", 180);

        nameCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        c.getValue().getCompanyName()
                )
        );

        TableColumn<PortfolioHolding, String> qtyCol =
                col("Shares", 80);

        qtyCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        String.valueOf(c.getValue().getQuantity())
                )
        );

        TableColumn<PortfolioHolding, String> avgCol =
                col("Avg Price", 100);

        avgCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        FormatUtils.formatPrice(
                                c.getValue().getAvgBuyPrice()
                        )
                )
        );

        TableColumn<PortfolioHolding, String> curCol =
                col("Cur Price", 100);

        curCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        FormatUtils.formatPrice(
                                c.getValue().getCurrentPrice()
                        )
                )
        );

        TableColumn<PortfolioHolding, String> investedCol =
                col("Invested", 110);

        investedCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        FormatUtils.formatCurrency(
                                c.getValue().getTotalInvested()
                        )
                )
        );

        TableColumn<PortfolioHolding, String> valueCol =
                col("Value", 110);

        valueCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        FormatUtils.formatCurrency(
                                c.getValue().getCurrentValue()
                        )
                )
        );

        TableColumn<PortfolioHolding, String> plCol =
                col("P&L", 110);

        plCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        FormatUtils.formatProfitLoss(
                                c.getValue().getProfitLoss()
                        )
                )
        );

        plCol.setCellFactory(tc -> new TableCell<>() {

            @Override
            protected void updateItem(String item, boolean empty) {

                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }

                setText(item);

                setStyle(item.startsWith("+")
                        ? "-fx-text-fill:#00C853; -fx-font-weight:bold;"
                        : "-fx-text-fill:#FF3B30; -fx-font-weight:bold;");
            }
        });

        TableColumn<PortfolioHolding, String> plPctCol =
                col("P&L %", 90);

        plPctCol.setCellValueFactory(c ->
                new SimpleStringProperty(
                        FormatUtils.formatPercent(
                                c.getValue().getProfitLossPct()
                        )
                )
        );

        // Sell Button Column
        TableColumn<PortfolioHolding, Void> sellCol =
                new TableColumn<>("Sell");

        sellCol.setPrefWidth(90);

        sellCol.setCellFactory(tc -> new TableCell<>() {

            private final Button btn = new Button("Sell");

            {
                btn.getStyleClass().add("sell-btn-sm");

                btn.setOnAction(e -> {

                    PortfolioHolding h =
                            getTableView().getItems().get(getIndex());

                    showSellDialog(h);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                setGraphic(empty ? null : btn);
            }
        });

        table.getColumns().addAll(
                symCol,
                nameCol,
                qtyCol,
                avgCol,
                curCol,
                investedCol,
                valueCol,
                plCol,
                plPctCol,
                sellCol
        );

        content.getChildren().addAll(
                title,
                buildSummaryRow(),
                toolbar,
                table
        );

        root.setCenter(content);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Summary Row
    // ─────────────────────────────────────────────────────────────────────────

    private HBox buildSummaryRow() {

        HBox row = new HBox(16);

        totalInvestedLbl = new Label("$0.00");
        totalValueLbl = new Label("$0.00");
        totalPLLbl = new Label("$0.00");

        row.getChildren().addAll(
                wrapChip("Total Invested", totalInvestedLbl),
                wrapChip("Current Value", totalValueLbl),
                wrapChip("Total P&L", totalPLLbl)
        );

        return row;
    }

    private VBox wrapChip(String label, Label valueLabel) {

        VBox box = new VBox(4);

        box.getStyleClass().add("summary-chip");

        box.setPadding(new Insets(14, 20, 14, 20));

        Label lbl = new Label(label);

        lbl.getStyleClass().add("chip-title");

        valueLabel.getStyleClass().add("chip-value");

        box.getChildren().addAll(lbl, valueLabel);

        return box;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Update Summary
    // ─────────────────────────────────────────────────────────────────────────

    private void updateSummary() {

        double invested = holdings.stream()
                .mapToDouble(PortfolioHolding::getTotalInvested)
                .sum();

        double value = holdings.stream()
                .mapToDouble(PortfolioHolding::getCurrentValue)
                .sum();

        double pl = value - invested;

        totalInvestedLbl.setText(
                FormatUtils.formatCurrency(invested)
        );

        totalValueLbl.setText(
                FormatUtils.formatCurrency(value)
        );

        totalPLLbl.setText(
                FormatUtils.formatProfitLoss(pl)
        );

        totalPLLbl.setStyle(
                pl >= 0
                        ? "-fx-text-fill:#00C853;"
                        : "-fx-text-fill:#FF3B30;"
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Sell Dialog
    // ─────────────────────────────────────────────────────────────────────────

    private void showSellDialog(PortfolioHolding h) {

        Dialog<Integer> dialog = new Dialog<>();

        dialog.setTitle("Sell " + h.getStockSymbol());

        dialog.setHeaderText(
                String.format(
                        "Sell %s\nYou own: %d shares | Current Price: %s",
                        h.getCompanyName(),
                        h.getQuantity(),
                        FormatUtils.formatPrice(h.getCurrentPrice())
                )
        );

        ButtonType sellType =
                new ButtonType("Sell", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                sellType,
                ButtonType.CANCEL
        );

        VBox body = new VBox(14);
        body.setPadding(new Insets(16));

        Spinner<Integer> qtySpinner =
                new Spinner<>(1, h.getQuantity(), 1);

        qtySpinner.setEditable(true);

        Label proceedsLabel = new Label();

        Runnable update = () -> {

            double proceeds =
                    qtySpinner.getValue() * h.getCurrentPrice();

            proceedsLabel.setText(
                    "Proceeds: "
                            + FormatUtils.formatCurrency(proceeds)
            );
        };

        qtySpinner.valueProperty().addListener(
                (obs, o, n) -> update.run()
        );

        update.run();

        body.getChildren().addAll(
                new Label("Quantity to sell:"),
                qtySpinner,
                proceedsLabel
        );

        dialog.getDialogPane().setContent(body);

        dialog.setResultConverter(
                btn -> btn == sellType
                        ? qtySpinner.getValue()
                        : null
        );

        dialog.showAndWait().ifPresent(qty -> {

            Stock stock = marketService.getStockList().stream()
                    .filter(s -> s.getId() == h.getStockId())
                    .findFirst()
                    .orElse(null);

            if (stock == null) {
                showAlert("Stock not found.");
                return;
            }

            TradingService.TradeResult result =
                    tradingService.sell(user, stock, qty);

            Alert alert = new Alert(
                    result.isSuccess()
                            ? Alert.AlertType.INFORMATION
                            : Alert.AlertType.WARNING
            );

            alert.setTitle(
                    result.isSuccess()
                            ? "Sale Successful"
                            : "Sale Failed"
            );

            alert.setContentText(result.getMessage());

            alert.showAndWait();

            if (result.isSuccess()) {
                refresh();
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Export
    // ─────────────────────────────────────────────────────────────────────────

    private void exportCSV() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Export Portfolio as CSV");

        chooser.setInitialFileName(
                "portfolio_" + user.getUsername() + ".csv"
        );

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV", "*.csv")
        );

        File file =
                chooser.showSaveDialog(root.getScene().getWindow());

        if (file != null) {

            boolean ok =
                    exportService.exportPortfolioCSV(
                            user,
                            holdings,
                            file
                    );

            showAlert(ok
                    ? "Portfolio exported successfully."
                    : "Export failed.");
        }
    }

    private void exportTXT() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Export Portfolio as TXT");

        chooser.setInitialFileName(
                "portfolio_" + user.getUsername() + ".txt"
        );

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text", "*.txt")
        );

        File file =
                chooser.showSaveDialog(root.getScene().getWindow());

        if (file != null) {

            boolean ok =
                    exportService.exportPortfolioTXT(
                            user,
                            holdings,
                            file
                    );

            showAlert(ok
                    ? "Portfolio exported successfully."
                    : "Export failed.");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private <S, T> TableColumn<S, T> col(
            String text,
            double width
    ) {

        TableColumn<S, T> col = new TableColumn<>(text);

        col.setPrefWidth(width);

        return col;
    }

    private void showAlert(String msg) {

        Alert a = new Alert(Alert.AlertType.INFORMATION);

        a.setHeaderText(null);

        a.setContentText(msg);

        a.showAndWait();
    }
}