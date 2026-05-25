package com.stocktrading.model;

/**
 * Represents a user's holding in a particular stock.
 */
public class PortfolioHolding {

    private int    id;
    private int    userId;
    private int    stockId;
    private String stockSymbol;
    private String companyName;
    private int    quantity;
    private double avgBuyPrice;
    private double totalInvested;
    private double currentPrice;   // populated at runtime from live stock data

    // ── Constructors ─────────────────────────────────────────────────────────

    public PortfolioHolding() {}

    public PortfolioHolding(int userId, int stockId, String symbol,
                            int quantity, double avgBuyPrice) {
        this.userId      = userId;
        this.stockId     = stockId;
        this.stockSymbol = symbol;
        this.quantity    = quantity;
        this.avgBuyPrice = avgBuyPrice;
        this.totalInvested = quantity * avgBuyPrice;
    }

    // ── Business / derived values ─────────────────────────────────────────────

    public double getCurrentValue()   { return quantity * currentPrice; }
    public double getProfitLoss()     { return getCurrentValue() - totalInvested; }
    public double getProfitLossPct()  {
        if (totalInvested == 0) return 0.0;
        return (getProfitLoss() / totalInvested) * 100.0;
    }
    public boolean isProfit() { return getProfitLoss() >= 0; }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int    getId()                       { return id; }
    public void   setId(int v)                  { this.id = v; }

    public int    getUserId()                   { return userId; }
    public void   setUserId(int v)              { this.userId = v; }

    public int    getStockId()                  { return stockId; }
    public void   setStockId(int v)             { this.stockId = v; }

    public String getStockSymbol()              { return stockSymbol; }
    public void   setStockSymbol(String v)      { this.stockSymbol = v; }

    public String getCompanyName()              { return companyName; }
    public void   setCompanyName(String v)      { this.companyName = v; }

    public int    getQuantity()                 { return quantity; }
    public void   setQuantity(int v)            { this.quantity = v; }

    public double getAvgBuyPrice()              { return avgBuyPrice; }
    public void   setAvgBuyPrice(double v)      { this.avgBuyPrice = v; }

    public double getTotalInvested()            { return totalInvested; }
    public void   setTotalInvested(double v)    { this.totalInvested = v; }

    public double getCurrentPrice()             { return currentPrice; }
    public void   setCurrentPrice(double v)     { this.currentPrice = v; }
}
