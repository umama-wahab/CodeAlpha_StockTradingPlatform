package com.stocktrading.service;

import com.stocktrading.model.Stock;
import com.stocktrading.model.User;

/**
 * Abstraction layer for the trading engine.
 * Allows multiple implementations (live, paper, backtesting, etc.)
 */
public interface TradingEngine {

    /**
     * Execute a buy order.
     * @param user     the buying user
     * @param stock    the stock to purchase
     * @param quantity number of shares
     * @return TradeResult indicating success or failure with details
     */
    TradingService.TradeResult buy(User user, Stock stock, int quantity);

    /**
     * Execute a sell order.
     * @param user     the selling user
     * @param stock    the stock to sell
     * @param quantity number of shares
     * @return TradeResult indicating success or failure with details
     */
    TradingService.TradeResult sell(User user, Stock stock, int quantity);
}
