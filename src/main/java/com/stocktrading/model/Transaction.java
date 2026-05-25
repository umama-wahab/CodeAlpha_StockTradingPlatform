package com.stocktrading.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single buy or sell transaction.
 */
public class Transaction {

    public enum Type { BUY, SELL }

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ── Fields ───────────────────────────────────────────────────────────────
    private int           id;
    private int           userId;
    private int           stockId;
    private String        stockSymbol;
    private String        companyName;
    private Type          type;
    private int           quantity;
    private double        price;
    private double        totalAmount;
    private double        profitLoss;
    private LocalDateTime transactionAt;
    private String        notes;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Transaction() {}

    public Transaction(int userId, int stockId, String stockSymbol,
                       Type type, int quantity, double price) {
        this.userId      = userId;
        this.stockId     = stockId;
        this.stockSymbol = stockSymbol;
        this.type        = type;
        this.quantity    = quantity;
        this.price       = price;
        this.totalAmount = quantity * price;
        this.transactionAt = LocalDateTime.now();
    }

    // ── Business methods ─────────────────────────────────────────────────────

    public boolean isBuy()  { return type == Type.BUY; }
    public boolean isSell() { return type == Type.SELL; }

    public String getFormattedDate() {
        return transactionAt != null ? transactionAt.format(FORMATTER) : "";
    }

    public String getTypeLabel() { return type != null ? type.name() : ""; }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public int    getId()                       { return id; }
    public void   setId(int id)                 { this.id = id; }

    public int    getUserId()                   { return userId; }
    public void   setUserId(int v)              { this.userId = v; }

    public int    getStockId()                  { return stockId; }
    public void   setStockId(int v)             { this.stockId = v; }

    public String getStockSymbol()              { return stockSymbol; }
    public void   setStockSymbol(String v)      { this.stockSymbol = v; }

    public String getCompanyName()              { return companyName; }
    public void   setCompanyName(String v)      { this.companyName = v; }

    public Type   getType()                     { return type; }
    public void   setType(Type v)               { this.type = v; }

    public int    getQuantity()                 { return quantity; }
    public void   setQuantity(int v)            { this.quantity = v; }

    public double getPrice()                    { return price; }
    public void   setPrice(double v)            { this.price = v; }

    public double getTotalAmount()              { return totalAmount; }
    public void   setTotalAmount(double v)      { this.totalAmount = v; }

    public double getProfitLoss()               { return profitLoss; }
    public void   setProfitLoss(double v)       { this.profitLoss = v; }

    public LocalDateTime getTransactionAt()             { return transactionAt; }
    public void          setTransactionAt(LocalDateTime v){ this.transactionAt = v; }

    public String getNotes()                    { return notes; }
    public void   setNotes(String v)            { this.notes = v; }
}
