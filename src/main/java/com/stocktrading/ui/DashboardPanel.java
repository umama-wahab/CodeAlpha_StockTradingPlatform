package com.stocktrading.ui;

import com.stocktrading.database.PortfolioDAO;
import com.stocktrading.database.StockDAO;
import com.stocktrading.model.PortfolioHolding;
import com.stocktrading.model.Stock;
import com.stocktrading.model.User;
import com.stocktrading.service.MarketSimulatorService;
import com.stocktrading.utils.FormatUtils;
import javafx.collections.ListChangeListener;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * Dashboard panel showing portfolio summary, top gainers/losers, and market overview.
 */
public class DashboardPanel {

    private final User                   user;
    private final MarketSimulatorService marketService;
    private final PortfolioDAO           portfolioDAO = new PortfolioDAO();
    private final StockDAO               stockDAO     = new StockDAO();

    private final BorderPane root = new BorderPane();

    // Summary labels updated live
    private Label totalValueLabel;
    private Label totalPLLabel;
    private Label balanceLabel;
    private Label holdingsLabel;
    private VBox  gainersBox;
    private VBox  losersBox;

    public DashboardPanel(User user, MarketSimulatorService marketService) {
        this.user          = user;
        this.marketService = marketService;
        buildUI();
        refresh();

        // Refresh on market price changes
        marketService.getStockList().addListener((ListChangeListener<Stock>) c -> refresh());
    }

    public Node getRoot() { return root; }

    // ── Build ─────────────────────────────────────────────────────────────────

    private void buildUI() {
        root.getStyleClass().add("panel-root");

        VBox content = new VBox(24);
        content.setPadding(new Insets(28));

        // ── Header ────────────────────────────────────────────────────────────
        Label title = new Label("Dashboard");
        title.getStyleClass().add("panel-title");
        Label sub   = new Label("Welcome back, " + user.getFullName());
        sub.getStyleClass().add("panel-subtitle");

        VBox header = new VBox(4, title, sub);

        // ── Summary cards ─────────────────────────────────────────────────────
        HBox cards = new HBox(16);
        cards.getChildren().addAll(
                buildCard("💰 Cash Balance",    balanceLabel = summaryValue("$0.00"),   "balance-card"),
                buildCard("📈 Portfolio Value",  totalValueLabel = summaryValue("$0.00"), "value-card"),
                buildCard("💹 Total P&L",        totalPLLabel = summaryValue("$0.00"),   "pl-card"),
                buildCard("🏦 Holdings",         holdingsLabel = summaryValue("0"),      "holdings-card")
        );
        cards.getChildren().forEach(c -> HBox.setHgrow(c, Priority.ALWAYS));

        // ── Market movers ─────────────────────────────────────────────────────
        HBox movers = new HBox(20);
        gainersBox = new VBox(8);
        losersBox  = new VBox(8);
        VBox gainersCard = buildMoversSection("🟢 Top Gainers", gainersBox);
        VBox losersCard  = buildMoversSection("🔴 Top Losers",  losersBox);
        movers.getChildren().addAll(gainersCard, losersCard);
        HBox.setHgrow(gainersCard, Priority.ALWAYS);
        HBox.setHgrow(losersCard,  Priority.ALWAYS);

        // ── Market ticker ─────────────────────────────────────────────────────
        VBox tickerSection = buildTickerSection();

        content.getChildren().addAll(header, cards, movers, tickerSection);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("content-scroll");

        root.setCenter(scroll);
    }

    private VBox buildCard(String heading, Label valueLabel, String styleClass) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("summary-card", styleClass);
        card.setPadding(new Insets(20));

        Label title = new Label(heading);
        title.getStyleClass().add("card-title");

        card.getChildren().addAll(title, valueLabel);
        return card;
    }

    private Label summaryValue(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("card-value");
        return l;
    }

    private VBox buildMoversSection(String title, VBox contentBox) {
        VBox card = new VBox(12);
        card.getStyleClass().add("movers-card");
        card.setPadding(new Insets(20));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");

        card.getChildren().addAll(titleLabel, contentBox);
        return card;
    }

    private VBox buildTickerSection() {
        VBox section = new VBox(12);
        Label title  = new Label("📊 Market Overview");
        title.getStyleClass().add("section-title");

        TableView<Stock> table = new TableView<>(marketService.getStockList());
        table.getStyleClass().add("market-table");
        table.setMaxHeight(220);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Stock,String> symCol  = col("Symbol", 90);
        symCol.setCellValueFactory(c -> c.getValue().symbolProperty());

        TableColumn<Stock,String> nameCol = col("Company", 200);
        nameCol.setCellValueFactory(c -> c.getValue().companyNameProperty());

        TableColumn<Stock,String> priceCol = col("Price", 100);
        priceCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        FormatUtils.formatPrice(c.getValue().getCurrentPrice())));

        TableColumn<Stock,String> chgCol = col("Change %", 100);
        chgCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        FormatUtils.formatPercent(c.getValue().getDailyChange())));
        chgCol.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                boolean gain = item.startsWith("+");
                setStyle(gain ? "-fx-text-fill:#00C853; -fx-font-weight:bold;"
                              : "-fx-text-fill:#FF3B30; -fx-font-weight:bold;");
            }
        });

        TableColumn<Stock,String> volCol = col("Volume", 100);
        volCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        FormatUtils.formatVolume(c.getValue().getVolume())));

        table.getColumns().addAll(symCol, nameCol, priceCol, chgCol, volCol);
        section.getChildren().addAll(title, table);
        return section;
    }

    private <S,T> TableColumn<S,T> col(String text, double width) {
        TableColumn<S,T> col = new TableColumn<>(text);
        col.setPrefWidth(width);
        return col;
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    public void refresh() {
        List<PortfolioHolding> holdings = portfolioDAO.findByUser(user.getId());

        // Enrich with current prices
        for (PortfolioHolding h : holdings) {
            marketService.getStockList().stream()
                    .filter(s -> s.getId() == h.getStockId())
                    .findFirst()
                    .ifPresent(s -> h.setCurrentPrice(s.getCurrentPrice()));
        }

        double totalValue    = holdings.stream().mapToDouble(PortfolioHolding::getCurrentValue).sum();
        double totalInvested = holdings.stream().mapToDouble(PortfolioHolding::getTotalInvested).sum();
        double totalPL       = totalValue - totalInvested;

        javafx.application.Platform.runLater(() -> {
            balanceLabel.setText(FormatUtils.formatCurrency(user.getBalance()));
            totalValueLabel.setText(FormatUtils.formatCurrency(totalValue));
            holdingsLabel.setText(String.valueOf(holdings.size()));

            totalPLLabel.setText(FormatUtils.formatProfitLoss(totalPL));
            totalPLLabel.setStyle(totalPL >= 0
                    ? "-fx-text-fill:#00C853;" : "-fx-text-fill:#FF3B30;");

            refreshMovers();
        });
    }

    private void refreshMovers() {
        List<Stock> gainers = stockDAO.getTopGainers(5);
        List<Stock> losers  = stockDAO.getTopLosers(5);

        gainersBox.getChildren().setAll(gainers.stream().map(this::moverRow).toList());
        losersBox.getChildren().setAll(losers.stream().map(this::moverRow).toList());
    }

    private HBox moverRow(Stock s) {
        HBox row = new HBox();
        row.getStyleClass().add("mover-row");
        row.setAlignment(Pos.CENTER_LEFT);

        Label sym   = new Label(s.getSymbol());
        sym.getStyleClass().add("mover-symbol");
        sym.setPrefWidth(70);

        Region sp   = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label price  = new Label(FormatUtils.formatPrice(s.getCurrentPrice()));
        price.getStyleClass().add("mover-price");

        Label change = new Label(FormatUtils.formatPercent(s.getDailyChange()));
        change.getStyleClass().add("mover-change");
        change.setPrefWidth(80);
        change.setAlignment(Pos.CENTER_RIGHT);
        boolean up = s.getDailyChange() >= 0;
        change.setStyle(up ? "-fx-text-fill:#00C853;" : "-fx-text-fill:#FF3B30;");

        row.getChildren().addAll(sym, sp, price, change);
        return row;
    }
}
