package com.stocktrading.service;

import com.stocktrading.database.PortfolioDAO;
import com.stocktrading.database.TransactionDAO;
import com.stocktrading.database.UserDAO;
import com.stocktrading.model.*;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Core trading engine.  Executes buy/sell orders with validation,
 * updates portfolios, and records transactions atomically.
 *
 * Implements the TradingEngine interface (abstraction / polymorphism).
 */
public class TradingService implements TradingEngine {

    private static final Logger LOGGER = Logger.getLogger(TradingService.class.getName());

    private final UserDAO        userDAO;
    private final PortfolioDAO   portfolioDAO;
    private final TransactionDAO transactionDAO;

    public TradingService() {
        this.userDAO        = new UserDAO();
        this.portfolioDAO   = new PortfolioDAO();
        this.transactionDAO = new TransactionDAO();
    }

    // ── TradingEngine contract ────────────────────────────────────────────────

    @Override
    public TradeResult buy(User user, Stock stock, int quantity) {
        if (quantity <= 0)
            return TradeResult.failure("Quantity must be greater than zero.");
        if (stock == null)
            return TradeResult.failure("Invalid stock selected.");

        double cost = quantity * stock.getCurrentPrice();
        if (!user.hasSufficientBalance(cost))
            return TradeResult.failure(String.format(
                    "Insufficient balance. Required: $%.2f | Available: $%.2f",
                    cost, user.getBalance()));

        // ── Deduct balance ────────────────────────────────────────────────────
        double newBalance = user.getBalance() - cost;
        if (!userDAO.updateBalance(user.getId(), newBalance))
            return TradeResult.failure("Failed to update account balance.");
        user.setBalance(newBalance);

        // ── Update / create holding ───────────────────────────────────────────
        Optional<PortfolioHolding> existing = portfolioDAO.findHolding(user.getId(), stock.getId());
        PortfolioHolding holding;
        if (existing.isPresent()) {
            holding = existing.get();
            int     newQty      = holding.getQuantity() + quantity;
            double  newInvested = holding.getTotalInvested() + cost;
            double  newAvg      = newInvested / newQty;
            holding.setQuantity(newQty);
            holding.setAvgBuyPrice(newAvg);
            holding.setTotalInvested(newInvested);
        } else {
            holding = new PortfolioHolding(user.getId(), stock.getId(),
                    stock.getSymbol(), quantity, stock.getCurrentPrice());
        }
        if (!portfolioDAO.saveHolding(holding))
            return TradeResult.failure("Failed to update portfolio.");

        // ── Record transaction ────────────────────────────────────────────────
        Transaction tx = new Transaction(user.getId(), stock.getId(),
                stock.getSymbol(), Transaction.Type.BUY, quantity, stock.getCurrentPrice());
        tx.setCompanyName(stock.getCompanyName());
        transactionDAO.save(tx);

        LOGGER.info(String.format("BUY: user=%d stock=%s qty=%d price=%.2f total=%.2f",
                user.getId(), stock.getSymbol(), quantity, stock.getCurrentPrice(), cost));

        return TradeResult.success(
                String.format("Bought %d share(s) of %s at $%.2f each. Total: $%.2f",
                        quantity, stock.getSymbol(), stock.getCurrentPrice(), cost),
                tx);
    }

    @Override
    public TradeResult sell(User user, Stock stock, int quantity) {
        if (quantity <= 0)
            return TradeResult.failure("Quantity must be greater than zero.");

        Optional<PortfolioHolding> optHolding = portfolioDAO.findHolding(user.getId(), stock.getId());
        if (optHolding.isEmpty())
            return TradeResult.failure("You do not own any shares of " + stock.getSymbol() + ".");

        PortfolioHolding holding = optHolding.get();
        if (holding.getQuantity() < quantity)
            return TradeResult.failure(String.format(
                    "Insufficient shares. You own %d, trying to sell %d.",
                    holding.getQuantity(), quantity));

        double proceeds   = quantity * stock.getCurrentPrice();
        double avgCost    = holding.getAvgBuyPrice() * quantity;
        double profitLoss = proceeds - avgCost;

        // ── Credit balance ────────────────────────────────────────────────────
        double newBalance = user.getBalance() + proceeds;
        if (!userDAO.updateBalance(user.getId(), newBalance))
            return TradeResult.failure("Failed to update account balance.");
        user.setBalance(newBalance);

        // ── Update holding ────────────────────────────────────────────────────
        int remainingQty = holding.getQuantity() - quantity;
        if (remainingQty == 0) {
            portfolioDAO.deleteHolding(user.getId(), stock.getId());
        } else {
            double newInvested = holding.getAvgBuyPrice() * remainingQty;
            holding.setQuantity(remainingQty);
            holding.setTotalInvested(newInvested);
            portfolioDAO.saveHolding(holding);
        }

        // ── Record transaction ────────────────────────────────────────────────
        Transaction tx = new Transaction(user.getId(), stock.getId(),
                stock.getSymbol(), Transaction.Type.SELL, quantity, stock.getCurrentPrice());
        tx.setCompanyName(stock.getCompanyName());
        tx.setProfitLoss(profitLoss);
        transactionDAO.save(tx);

        LOGGER.info(String.format("SELL: user=%d stock=%s qty=%d price=%.2f P&L=%.2f",
                user.getId(), stock.getSymbol(), quantity, stock.getCurrentPrice(), profitLoss));

        return TradeResult.success(
                String.format("Sold %d share(s) of %s at $%.2f. Proceeds: $%.2f | P&L: %+.2f",
                        quantity, stock.getSymbol(), stock.getCurrentPrice(), proceeds, profitLoss),
                tx);
    }

    // ── Inner result type ─────────────────────────────────────────────────────

    /**
     * Value object returned from every trade operation.
     */
    public static class TradeResult {
        private final boolean     success;
        private final String      message;
        private final Transaction transaction;

        private TradeResult(boolean success, String message, Transaction tx) {
            this.success     = success;
            this.message     = message;
            this.transaction = tx;
        }

        public static TradeResult success(String msg, Transaction tx) {
            return new TradeResult(true, msg, tx);
        }
        public static TradeResult failure(String msg) {
            return new TradeResult(false, msg, null);
        }

        public boolean     isSuccess()    { return success; }
        public String      getMessage()   { return message; }
        public Transaction getTransaction() { return transaction; }
    }
}
