package com.stocktrading.ui;

import com.stocktrading.model.Stock;
import com.stocktrading.model.User;
import com.stocktrading.service.MarketSimulatorService;
import com.stocktrading.service.TradingService;
import com.stocktrading.utils.FormatUtils;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Market panel: live stock table with search, buy/sell buttons.
 */
public class MarketPanel {

    private final User                   user;
    private final MarketSimulatorService marketService;
    private final TradingService         tradingService = new TradingService();

    private final BorderPane root = new BorderPane();
    private TableView<Stock> table;
    private TextField        searchField;
    private Label            statusLabel;

    public MarketPanel(User user, MarketSimulatorService marketService) {
        this.user          = user;
        this.marketService = marketService;
        buildUI();
    }

    public Node getRoot() { return root; }

    // ── Build ─────────────────────────────────────────────────────────────────

    private void buildUI() {
        root.getStyleClass().add("panel-root");

        VBox content = new VBox(20);
        content.setPadding(new Insets(28));

        // ── Header ────────────────────────────────────────────────────────────
        Label title = new Label("📊 Live Market");
        title.getStyleClass().add("panel-title");

        // ── Toolbar ───────────────────────────────────────────────────────────
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.setPromptText("🔍  Search stocks...");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener((obs, o, n) -> filterTable(n));

        Label refreshInfo = new Label("Prices update every 3 seconds");
        refreshInfo.getStyleClass().add("hint-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label-inline");

        toolbar.getChildren().addAll(searchField, spacer, refreshInfo);

        // ── Table ─────────────────────────────────────────────────────────────
        table = new TableView<>(marketService.getStockList());
        table.getStyleClass().add("market-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Symbol
        TableColumn<Stock,String> symCol = new TableColumn<>("Symbol");
        symCol.setCellValueFactory(c -> c.getValue().symbolProperty());
        symCol.setPrefWidth(90);
        symCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-font-weight:bold;");
            }
        });

        // Company
        TableColumn<Stock,String> nameCol = new TableColumn<>("Company");
        nameCol.setCellValueFactory(c -> c.getValue().companyNameProperty());
        nameCol.setPrefWidth(180);

        // Sector
        TableColumn<Stock,String> sectorCol = new TableColumn<>("Sector");
        sectorCol.setCellValueFactory(c -> c.getValue().sectorProperty());
        sectorCol.setPrefWidth(110);

        // Price
        TableColumn<Stock,String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(c ->
                new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getCurrentPrice())));
        priceCol.setPrefWidth(100);

        // Open
        TableColumn<Stock,String> openCol = new TableColumn<>("Open");
        openCol.setCellValueFactory(c ->
                new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getOpenPrice())));
        openCol.setPrefWidth(100);

        // High
        TableColumn<Stock,String> highCol = new TableColumn<>("High");
        highCol.setCellValueFactory(c ->
                new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getHighPrice())));
        highCol.setPrefWidth(100);

        // Low
        TableColumn<Stock,String> lowCol = new TableColumn<>("Low");
        lowCol.setCellValueFactory(c ->
                new SimpleStringProperty(FormatUtils.formatPrice(c.getValue().getLowPrice())));
        lowCol.setPrefWidth(100);

        // Change %
        TableColumn<Stock,String> chgCol = new TableColumn<>("Change %");
        chgCol.setCellValueFactory(c ->
                new SimpleStringProperty(FormatUtils.formatPercent(c.getValue().getDailyChange())));
        chgCol.setPrefWidth(110);
        chgCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                boolean gain = !item.startsWith("-");
                setStyle(gain
                        ? "-fx-text-fill:#00C853; -fx-font-weight:bold;"
                        : "-fx-text-fill:#FF3B30; -fx-font-weight:bold;");
            }
        });

        // Volume
        TableColumn<Stock,String> volCol = new TableColumn<>("Volume");
        volCol.setCellValueFactory(c ->
                new SimpleStringProperty(FormatUtils.formatVolume(c.getValue().getVolume())));
        volCol.setPrefWidth(100);

        // Market Cap
        TableColumn<Stock,String> capCol = new TableColumn<>("Mkt Cap");
        capCol.setCellValueFactory(c ->
                new SimpleStringProperty(FormatUtils.formatMarketCap(c.getValue().getMarketCap())));
        capCol.setPrefWidth(110);

        // Actions
        TableColumn<Stock,Void> actCol = new TableColumn<>("Trade");
        actCol.setPrefWidth(130);
        actCol.setCellFactory(tc -> new TableCell<>() {
            private final Button buyBtn  = new Button("Buy");
            private final Button sellBtn = new Button("Sell");
            private final HBox   box     = new HBox(6, buyBtn, sellBtn);
            {
                buyBtn.getStyleClass().add("buy-btn-sm");
                sellBtn.getStyleClass().add("sell-btn-sm");
                box.setAlignment(Pos.CENTER);
                buyBtn.setOnAction(e -> {
                    Stock s = getTableView().getItems().get(getIndex());
                    showTradeDialog(s, true);
                });
                sellBtn.setOnAction(e -> {
                    Stock s = getTableView().getItems().get(getIndex());
                    showTradeDialog(s, false);
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(symCol, nameCol, sectorCol, priceCol, openCol,
                highCol, lowCol, chgCol, volCol, capCol, actCol);

        content.getChildren().addAll(title, toolbar, statusLabel, table);
        root.setCenter(content);
    }

    // ── Filter ────────────────────────────────────────────────────────────────

    private void filterTable(String query) {
        if (query == null || query.isBlank()) {
            table.setItems(marketService.getStockList());
            return;
        }
        String lower = query.toLowerCase();
        table.setItems(marketService.getStockList().filtered(s ->
                s.getSymbol().toLowerCase().contains(lower) ||
                s.getCompanyName().toLowerCase().contains(lower) ||
                (s.getSector() != null && s.getSector().toLowerCase().contains(lower))));
    }

    // ── Trade dialog ──────────────────────────────────────────────────────────

    private void showTradeDialog(Stock stock, boolean isBuy) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle((isBuy ? "Buy" : "Sell") + " — " + stock.getSymbol());
        dialog.setHeaderText(String.format("%s %s\nCurrent Price: %s",
                isBuy ? "Buy" : "Sell", stock.getCompanyName(),
                FormatUtils.formatPrice(stock.getCurrentPrice())));

        ButtonType confirmType = new ButtonType(isBuy ? "Buy" : "Sell", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmType, ButtonType.CANCEL);
        dialog.getDialogPane().getStyleClass().add("trade-dialog");

        VBox body = new VBox(14);
        body.setPadding(new Insets(16));

        Spinner<Integer> qtySpinner = new Spinner<>(1, 100000, 1);
        qtySpinner.setEditable(true);
        qtySpinner.setPrefWidth(200);

        Label costLabel  = new Label();
        costLabel.getStyleClass().add("cost-label");

        Runnable updateCost = () -> {
            int qty     = qtySpinner.getValue();
            double cost = qty * stock.getCurrentPrice();
            costLabel.setText("Total: " + FormatUtils.formatCurrency(cost));
        };
        qtySpinner.valueProperty().addListener((obs, o, n) -> updateCost.run());
        updateCost.run();

        body.getChildren().addAll(
                new Label("Quantity:"), qtySpinner,
                costLabel);

        dialog.getDialogPane().setContent(body);
        dialog.setResultConverter(btn ->
                btn == confirmType ? qtySpinner.getValue() : null);

        dialog.showAndWait().ifPresent(qty -> {
            TradingService.TradeResult result = isBuy
                    ? tradingService.buy(user, stock, qty)
                    : tradingService.sell(user, stock, qty);

            showResultAlert(result, isBuy);
        });
    }

    private void showResultAlert(TradingService.TradeResult result, boolean isBuy) {
        Alert alert = new Alert(result.isSuccess()
                ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING);
        alert.setTitle(result.isSuccess() ? "Trade Successful" : "Trade Failed");
        alert.setHeaderText(result.isSuccess()
                ? (isBuy ? "Purchase confirmed!" : "Sale confirmed!")
                : "Unable to complete trade");
        alert.setContentText(result.getMessage());
        alert.showAndWait();
    }
}
