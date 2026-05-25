package com.stocktrading.service;

import com.stocktrading.database.StockDAO;
import com.stocktrading.model.Stock;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Background service that simulates real-time stock market price fluctuations.
 * Runs on a dedicated ScheduledExecutorService, pushes updates to JavaFX
 * ObservableList via Platform.runLater() so UI bindings update automatically.
 */
public class MarketSimulatorService {

    private static final Logger  LOGGER          = Logger.getLogger(MarketSimulatorService.class.getName());
    private static final long    UPDATE_INTERVAL  = 3L;   // seconds
    private static final double  MAX_FLUCTUATION  = 0.015; // ±1.5% per tick
    private static final double  TREND_FACTOR     = 0.002; // slight upward drift

    private final StockDAO                   stockDAO;
    private final Random                     random;
    private       ScheduledExecutorService   executor;
    private final ObservableList<Stock>      stockList;

    private volatile boolean running = false;

    public MarketSimulatorService() {
        this.stockDAO  = new StockDAO();
        this.random    = new Random();
        this.stockList = FXCollections.observableArrayList();
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    public void start() {
        if (running) return;
        running  = true;
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "market-simulator");
            t.setDaemon(true);
            return t;
        });

        // Load initial data
        loadStocks();

        // Schedule periodic updates
        executor.scheduleAtFixedRate(this::updatePrices,
                UPDATE_INTERVAL, UPDATE_INTERVAL, TimeUnit.SECONDS);
        LOGGER.info("Market simulator started.");
    }

    public void stop() {
        running = false;
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
            LOGGER.info("Market simulator stopped.");
        }
    }

    // ── Data access ───────────────────────────────────────────────────────────

    public ObservableList<Stock> getStockList() { return stockList; }

    public void loadStocks() {
        List<Stock> freshStocks = stockDAO.findAllActive();
        Platform.runLater(() -> {
            stockList.setAll(freshStocks);
        });
    }

    // ── Price simulation ──────────────────────────────────────────────────────

    private void updatePrices() {
        if (!running || stockList.isEmpty()) return;
        try {
            for (Stock stock : stockList) {
                double currentPrice = stock.getCurrentPrice();
                double fluctuation  = (random.nextGaussian() * MAX_FLUCTUATION) + TREND_FACTOR;

                // Sector-based bias
                fluctuation += getSectorBias(stock.getSector());

                double newPrice = currentPrice * (1.0 + fluctuation);
                newPrice = Math.max(newPrice, 0.01); // floor at 1 cent
                newPrice = Math.round(newPrice * 100.0) / 100.0;

                // Volume fluctuation
                long newVolume = (long)(stock.getVolume() + (random.nextInt(50000) - 10000));
                newVolume = Math.max(newVolume, 0);

                final double finalPrice  = newPrice;
                final long   finalVolume = newVolume;

                Platform.runLater(() -> {
                    stock.applyNewPrice(finalPrice);
                    stock.setVolume(finalVolume);
                });

                // Persist to DB (every other tick to reduce write load)
                if (random.nextBoolean()) {
                    stock.setVolume(finalVolume);
                    stockDAO.updatePrice(stock);
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error during market price update.", e);
        }
    }

    /** Small per-sector trend bias. */
    private double getSectorBias(String sector) {
        if (sector == null) return 0.0;
        return switch (sector) {
            case "Technology"   ->  0.0003;
            case "Energy"       -> -0.0002;
            case "Healthcare"   ->  0.0001;
            case "Finance"      ->  0.0001;
            case "Entertainment"-> -0.0001;
            default             ->  0.0;
        };
    }

    public boolean isRunning() { return running; }
}
